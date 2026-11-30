package hotel.repositorio;

import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import hotel.prototype.PaqueteEstadia;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Plantillas de paquetes (tablas paquetes y paquete_servicio) que alimentan el registro del Prototype. */
public class PaqueteRepositorio {

    private final Usuario usuario;

    public PaqueteRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    public Map<String, PaqueteEstadia> cargar() {
        usuario.exigir(Permiso.PAQUETE_VER);
        Map<String, PaqueteEstadia> mapa = new LinkedHashMap<>();
        try (Connection cn = AccesoDB.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT p.clave, p.nombre, t.nombre, p.noches, p.descuento FROM paquetes p "
                    + "JOIN tipos_habitacion t ON t.id_tipo = p.id_tipo ORDER BY p.clave");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getString(1), new PaqueteEstadia(rs.getString(2), rs.getString(3),
                            rs.getInt(4), rs.getBigDecimal(5).doubleValue()));
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT ps.clave, s.nombre FROM paquete_servicio ps JOIN servicios s ON s.id_servicio = ps.id_servicio "
                    + "ORDER BY s.nombre");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PaqueteEstadia p = mapa.get(rs.getString(1));
                    if (p != null) {
                        p.agregarServicio(rs.getString(2));
                    }
                }
            }
            return mapa;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron cargar los paquetes", e);
        }
    }

    /** Inserta o actualiza la plantilla y sus servicios en una sola transacción. */
    public void guardar(String clave, PaqueteEstadia p) {
        usuario.exigir(Permiso.PAQUETE_GESTIONAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO paquetes (clave, nombre, id_tipo, noches, descuento) "
                    + "SELECT ?, ?, id_tipo, ?, ? FROM tipos_habitacion WHERE nombre = ? "
                    + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), id_tipo = VALUES(id_tipo), "
                    + "noches = VALUES(noches), descuento = VALUES(descuento)")) {
                ps.setString(1, clave);
                ps.setString(2, p.getNombre());
                ps.setInt(3, p.getNoches());
                ps.setBigDecimal(4, BigDecimal.valueOf(p.getDescuento()));
                ps.setString(5, p.getTipoHabitacion());
                if (ps.executeUpdate() == 0) {
                    throw new ErrorPersistencia("El tipo de habitación '" + p.getTipoHabitacion() + "' no existe.");
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM paquete_servicio WHERE clave = ?")) {
                ps.setString(1, clave);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO paquete_servicio (clave, id_servicio) SELECT ?, id_servicio FROM servicios WHERE nombre = ?")) {
                for (String servicio : p.getServiciosIncluidos()) {
                    ps.setString(1, clave);
                    ps.setString(2, servicio);
                    if (ps.executeUpdate() == 0) {
                        throw new ErrorPersistencia("El servicio '" + servicio + "' no existe en el catálogo de servicios.");
                    }
                }
            }
            cn.commit();
        } catch (SQLException | RuntimeException e) {
            AccesoDB.rollbackSilencioso(cn);
            if (e instanceof SQLException) {
                throw AccesoDB.error("No se pudo guardar el paquete", (SQLException) e);
            }
            throw (RuntimeException) e;
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    public void eliminar(String clave) {
        usuario.exigir(Permiso.PAQUETE_GESTIONAR);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM paquetes WHERE clave = ?")) {
            ps.setString(1, clave);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El paquete " + clave + " no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo eliminar el paquete", e);
        }
    }
}
