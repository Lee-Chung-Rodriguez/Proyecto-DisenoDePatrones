package hotel.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ejecutar (Run File) para comprobar la conexión real: versión del servidor, base, tablas, usuarios y rutinas.
 * Termina con código 1 si no se puede conectar o si falta el esquema.
 */
public class PruebaConexion {

    public static void main(String[] args) {
        try {
            AccesoDB.verificar();
            try (Connection cn = AccesoDB.getConnection(); Statement st = cn.createStatement()) {
                DatabaseMetaData md = cn.getMetaData();
                System.out.println("Conexion exitosa con " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
                System.out.println("Conectado como: " + md.getUserName() + "  |  base: " + cn.getCatalog());
                System.out.println("Tablas:    " + contar(st, "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'"));
                System.out.println("Rutinas:   " + contar(st, "SELECT COUNT(*) FROM information_schema.routines "
                        + "WHERE routine_schema = DATABASE()"));
                System.out.println("Usuarios:  " + contar(st, "SELECT COUNT(*) FROM usuarios"));
                System.out.println("Habitaciones: " + contar(st, "SELECT COUNT(*) FROM habitaciones"));
            }
        } catch (ErrorPersistencia | SQLException e) {
            System.out.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static int contar(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
