package hotel.seguridad;

import hotel.database.AccesoDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Valida el login contra la tabla usuarios de MySQL (mismo estilo que EmpleadoDao de AppEmpresa). */
public class UsuarioRepositorySQL implements UsuarioRepository {

    @Override
    public Usuario validar(String usuario, String clave) {
        Connection cn = null;
        PreparedStatement ps;
        ResultSet rs;
        Usuario u = null;
        try {
            cn = AccesoDB.getConnection();
            String sql = "select usuario, nombre, rol from usuarios where usuario=? and clave=?";
            ps = cn.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, ClaveHash.sha256(clave));
            rs = ps.executeQuery();
            if (rs.next()) {
                u = new Usuario(rs.getString("usuario"), rs.getString("nombre"), rs.getString("rol"));
            }
            rs.close();
            ps.close();
        } catch (SQLException | ClassNotFoundException e) {
            throw new IllegalStateException("No se pudo conectar a MySQL: " + e.getMessage(), e);
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (SQLException e) {
            }
        }
        return u;
    }
}
