package hotel.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Punto único de acceso a MySQL por JDBC. La configuración viene de {@link ConfigBD}.
 * Cada operación abre su conexión con try-with-resources y la cierra al terminar; una transacción
 * usa una sola conexión para todas sus sentencias (commit/rollback sobre esa conexión).
 */
public final class AccesoDB {

    private AccesoDB() {
    }

    /** Abre una conexión nueva; quien la recibe es responsable de cerrarla. */
    public static Connection getConnection() {
        ConfigBD cfg = ConfigBD.cargar();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(cfg.getUrl(), cfg.getUsuario(), cfg.getClave());
        } catch (ClassNotFoundException e) {
            throw new ErrorPersistencia("No se encontró el conector MySQL (lib/mysql-connector-j-8.3.0.jar).", e);
        } catch (SQLException e) {
            throw new ErrorPersistencia("No se pudo conectar a MySQL (" + cfg + "): " + e.getMessage()
                    + "\nVerifique que el servicio MySQL esté iniciado, que haya ejecutado sql/hotel_hospedaje.sql "
                    + "y que " + ConfigBD.ARCHIVO + " tenga las credenciales correctas.", e);
        }
    }

    /**
     * Comprueba la conexión y que el esquema exista; lanza ErrorPersistencia con un mensaje claro si algo falla.
     * La usan el arranque de la aplicación y {@link PruebaConexion}.
     */
    public static void verificar() {
        try (Connection cn = getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
            rs.next();
        } catch (SQLException e) {
            throw new ErrorPersistencia("Conectó a MySQL, pero el esquema no está completo: " + e.getMessage()
                    + "\nEjecute sql/hotel_hospedaje.sql en MySQL Workbench.", e);
        }
    }

    /**
     * Convierte un error SQL en ErrorPersistencia. Las reglas que la propia base rechaza con SIGNAL (SQLSTATE 45000:
     * permiso denegado, habitación no disponible, etc.) se muestran tal cual; el resto lleva el contexto de la operación.
     */
    public static ErrorPersistencia error(String contexto, SQLException e) {
        if ("45000".equals(e.getSQLState())) {
            return new ErrorPersistencia(e.getMessage(), e);
        }
        if (e.getErrorCode() == 1451) {
            return new ErrorPersistencia(contexto + ": el registro está en uso por otros datos y no puede eliminarse.", e);
        }
        if (e.getErrorCode() == 1062) {
            return new ErrorPersistencia(contexto + ": ya existe un registro con ese código o nombre.", e);
        }
        return new ErrorPersistencia(contexto + ": " + e.getMessage(), e);
    }

    /** Cierra la conexión sin propagar errores (uso en bloques finally de transacciones). */
    public static void cerrarSilencioso(AutoCloseable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (Exception ignorada) {
                // nada que hacer: el recurso ya no es utilizable
            }
        }
    }

    /** Deshace la transacción sin ocultar el error original. */
    public static void rollbackSilencioso(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException ignorada) {
                // la conexión se cierra enseguida; MySQL descartará lo no confirmado
            }
        }
    }
}
