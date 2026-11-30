package hotel.repositorio;

import hotel.database.AccesoDB;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Tabla configuracion (clave/valor): la lee y la actualiza el Singleton ConfiguracionHotel. */
public class ConfiguracionRepositorio {

    public Map<String, String> leer() {
        Map<String, String> valores = new LinkedHashMap<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT clave, valor FROM configuracion");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                valores.put(rs.getString(1), rs.getString(2));
            }
            return valores;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo leer la configuración del hotel", e);
        }
    }

    /** Guarda todos los valores en una sola transacción. */
    public void guardar(Usuario usuario, Map<String, String> valores) {
        usuario.exigir(Permiso.CONFIG_EDITAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO configuracion (clave, valor) VALUES (?, ?) ON DUPLICATE KEY UPDATE valor = VALUES(valor)")) {
                for (Map.Entry<String, String> e : valores.entrySet()) {
                    ps.setString(1, e.getKey());
                    ps.setString(2, e.getValue());
                    ps.executeUpdate();
                }
            }
            cn.commit();
        } catch (SQLException e) {
            AccesoDB.rollbackSilencioso(cn);
            throw AccesoDB.error("No se pudo guardar la configuración", e);
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }
}
