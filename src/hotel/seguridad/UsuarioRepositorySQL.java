package hotel.seguridad;

import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Set;

/**
 * Valida el login contra MySQL: sp_Usuario_Autenticar entrega el hash, Java lo verifica con PBKDF2
 * y sp_Usuario_Permisos carga los permisos del rol.
 */
public class UsuarioRepositorySQL implements UsuarioRepository {

    /** Hash de una clave descartable: se verifica aunque el usuario no exista para no revelar qué usuarios existen. */
    private static final String HASH_FICTICIO = ClaveHash.generar("sin-usuario");

    @Override
    public Usuario validar(String usuario, String clave) {
        if (usuario == null || usuario.isBlank() || clave == null || clave.isEmpty()) {
            return null;
        }
        try (Connection cn = AccesoDB.getConnection()) {
            int id;
            String nombre;
            String rol;
            String hash;
            boolean activo;
            try (CallableStatement cs = cn.prepareCall("{call sp_Usuario_Autenticar(?)}")) {
                cs.setString(1, usuario.trim());
                try (ResultSet rs = cs.executeQuery()) {
                    if (!rs.next()) {
                        ClaveHash.verificar(clave, HASH_FICTICIO);
                        return null;
                    }
                    id = rs.getInt("id_usuario");
                    nombre = rs.getString("nombre");
                    rol = rs.getString("rol");
                    hash = rs.getString("clave_hash");
                    activo = rs.getBoolean("activo");
                }
            }
            if (!ClaveHash.verificar(clave, hash) || !activo) {
                return null;
            }
            Set<Permiso> permisos = cargarPermisos(cn, id);
            try (CallableStatement cs = cn.prepareCall("{call sp_Usuario_RegistrarAcceso(?)}")) {
                cs.setInt(1, id);
                cs.executeUpdate();
            }
            return new Usuario(id, usuario.trim(), nombre, rol, permisos);
        } catch (SQLException e) {
            throw new ErrorPersistencia("No se pudo validar el inicio de sesión en MySQL: " + e.getMessage(), e);
        }
    }

    private Set<Permiso> cargarPermisos(Connection cn, int idUsuario) throws SQLException {
        Set<Permiso> permisos = EnumSet.noneOf(Permiso.class);
        try (CallableStatement cs = cn.prepareCall("{call sp_Usuario_Permisos(?)}")) {
            cs.setInt(1, idUsuario);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    try {
                        permisos.add(Permiso.valueOf(rs.getString(1)));
                    } catch (IllegalArgumentException desconocido) {
                        // permiso de la base que esta versión de la aplicación aún no usa: se ignora
                    }
                }
            }
        }
        return permisos;
    }
}
