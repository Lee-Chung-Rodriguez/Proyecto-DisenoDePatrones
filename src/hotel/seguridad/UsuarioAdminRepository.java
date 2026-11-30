package hotel.seguridad;

import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Gestión de usuarios y roles (módulo Configuración/Usuarios). Las claves se guardan solo como hash PBKDF2. */
public class UsuarioAdminRepository {

    /** Fila de usuario para mostrar en pantalla (nunca incluye la clave). */
    public static class Fila {
        public final int id;
        public final String usuario;
        public final String nombre;
        public final String rol;
        public final boolean activo;
        public final String ultimoAcceso;

        Fila(int id, String usuario, String nombre, String rol, boolean activo, String ultimoAcceso) {
            this.id = id;
            this.usuario = usuario;
            this.nombre = nombre;
            this.rol = rol;
            this.activo = activo;
            this.ultimoAcceso = ultimoAcceso;
        }

        @Override
        public String toString() {
            return usuario + " - " + nombre + " [" + rol + "]" + (activo ? "" : " (desactivado)")
                    + (ultimoAcceso.isEmpty() ? "" : " - último acceso " + ultimoAcceso);
        }
    }

    private static final int CLAVE_MINIMA = 8;

    private final Usuario actual;

    public UsuarioAdminRepository(Usuario actual) {
        this.actual = actual;
    }

    public List<Fila> listar() {
        actual.exigir(Permiso.USUARIO_VER);
        List<Fila> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT u.id_usuario, u.usuario, u.nombre, r.nombre, u.activo, u.ultimo_acceso "
                     + "FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol ORDER BY u.usuario");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Fila(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getBoolean(5),
                        rs.getTimestamp(6) == null ? "" : String.valueOf(rs.getTimestamp(6)).substring(0, 16)));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los usuarios", e);
        }
    }

    public List<String> listarRoles() {
        List<String> roles = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT nombre FROM roles ORDER BY id_rol");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(rs.getString(1));
            }
            return roles;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los roles", e);
        }
    }

    public void crear(String usuario, String nombre, String clave, String rol) {
        actual.exigir(Permiso.USUARIO_GESTIONAR);
        if (usuario == null || usuario.trim().length() < 3 || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El usuario (mínimo 3 caracteres) y el nombre son obligatorios.");
        }
        validarClave(clave);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO usuarios (usuario, nombre, clave_hash, id_rol) SELECT ?, ?, ?, id_rol FROM roles WHERE nombre = ?")) {
            ps.setString(1, usuario.trim());
            ps.setString(2, nombre.trim());
            ps.setString(3, ClaveHash.generar(clave));
            ps.setString(4, rol);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El rol '" + rol + "' no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo crear el usuario", e);
        }
    }

    /** Cambia nombre, rol y estado; no permite que el administrador se bloquee a sí mismo ni deje el sistema sin administradores. */
    public void actualizar(int id, String nombre, String rol, boolean activo) {
        actual.exigir(Permiso.USUARIO_GESTIONAR);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (id == actual.getId() && (!activo || !"ADMIN".equals(rol))) {
            throw new IllegalArgumentException("No puede desactivarse ni quitarse el rol ADMIN a sí mismo.");
        }
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE usuarios SET nombre = ?, activo = ?, id_rol = (SELECT id_rol FROM roles WHERE nombre = ?) WHERE id_usuario = ?")) {
                ps.setString(1, nombre.trim());
                ps.setBoolean(2, activo);
                ps.setString(3, rol);
                ps.setInt(4, id);
                if (ps.executeUpdate() == 0) {
                    throw new ErrorPersistencia("El usuario no existe o el rol '" + rol + "' no es válido.");
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT COUNT(*) FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol WHERE r.nombre = 'ADMIN' AND u.activo = 1");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    throw new ErrorPersistencia("Debe existir al menos un administrador activo.");
                }
            }
            cn.commit();
        } catch (SQLException | RuntimeException e) {
            AccesoDB.rollbackSilencioso(cn);
            if (e instanceof SQLException) {
                throw AccesoDB.error("No se pudo actualizar el usuario", (SQLException) e);
            }
            throw (RuntimeException) e;
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    public void cambiarClave(int id, String clave) {
        actual.exigir(Permiso.USUARIO_GESTIONAR);
        validarClave(clave);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE usuarios SET clave_hash = ? WHERE id_usuario = ?")) {
            ps.setString(1, ClaveHash.generar(clave));
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El usuario no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo cambiar la clave", e);
        }
    }

    private static void validarClave(String clave) {
        if (clave == null || clave.length() < CLAVE_MINIMA) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.");
        }
    }
}
