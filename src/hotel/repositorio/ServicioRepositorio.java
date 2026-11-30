package hotel.repositorio;

import hotel.comun.ServicioCatalogo;
import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Catálogo de servicios extra y servicios contratados por reserva (reserva_servicio). */
public class ServicioRepositorio {

    private final Usuario usuario;

    public ServicioRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<ServicioCatalogo> listar(boolean soloActivos) {
        usuario.exigir(Permiso.SERVICIO_VER);
        List<ServicioCatalogo> lista = new ArrayList<>();
        String sql = "SELECT id_servicio, codigo, nombre, precio, activo FROM servicios "
                + (soloActivos ? "WHERE activo = 1 " : "") + "ORDER BY nombre";
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los servicios", e);
        }
    }

    public void crear(String codigo, String nombre, double precio) {
        usuario.exigir(Permiso.SERVICIO_GESTIONAR);
        validar(codigo, nombre, precio);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("INSERT INTO servicios (codigo, nombre, precio) VALUES (?, ?, ?)")) {
            ps.setString(1, codigo.trim().toUpperCase());
            ps.setString(2, nombre.trim());
            ps.setBigDecimal(3, BigDecimal.valueOf(precio));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo registrar el servicio", e);
        }
    }

    public void actualizar(int id, String nombre, double precio, boolean activo) {
        usuario.exigir(Permiso.SERVICIO_GESTIONAR);
        validar("X", nombre, precio);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE servicios SET nombre = ?, precio = ?, activo = ? WHERE id_servicio = ?")) {
            ps.setString(1, nombre.trim());
            ps.setBigDecimal(2, BigDecimal.valueOf(precio));
            ps.setBoolean(3, activo);
            ps.setInt(4, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El servicio no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo actualizar el servicio", e);
        }
    }

    /** Elimina un servicio que no esté en uso (reservas o paquetes); si lo está, MySQL lo rechaza por la llave foránea. */
    public void eliminar(int id) {
        usuario.exigir(Permiso.SERVICIO_GESTIONAR);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM servicios WHERE id_servicio = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El servicio no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo eliminar el servicio", e);
        }
    }

    /** Servicios ya contratados en una reserva, con el precio congelado al contratarlos. */
    public Map<Integer, Double> contratados(String idReserva) {
        usuario.exigir(Permiso.SERVICIO_VER);
        Map<Integer, Double> mapa = new LinkedHashMap<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT id_servicio, precio_aplicado FROM reserva_servicio WHERE id_reserva = ?")) {
            ps.setString(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getInt(1), rs.getBigDecimal(2).doubleValue());
                }
            }
            return mapa;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron consultar los servicios de la reserva", e);
        }
    }

    /** Fija el conjunto de servicios de la reserva (transacción: quita los desmarcados y agrega los nuevos al precio vigente). */
    public void contratar(String idReserva, List<ServicioCatalogo> seleccion) {
        usuario.exigir(Permiso.SERVICIO_ASIGNAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement("SELECT estado FROM reservas WHERE id_reserva = ? FOR UPDATE")) {
                ps.setString(1, idReserva);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new ErrorPersistencia("La reserva " + idReserva + " no existe.");
                    }
                    String estado = rs.getString(1);
                    if (!"CONFIRMADA".equals(estado) && !"EN_CURSO".equals(estado)) {
                        throw new ErrorPersistencia("Solo se pueden contratar servicios en reservas CONFIRMADAS o EN_CURSO.");
                    }
                }
            }
            Map<Integer, Double> actuales = new LinkedHashMap<>();
            try (PreparedStatement ps = cn.prepareStatement("SELECT id_servicio, precio_aplicado FROM reserva_servicio WHERE id_reserva = ?")) {
                ps.setString(1, idReserva);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        actuales.put(rs.getInt(1), rs.getBigDecimal(2).doubleValue());
                    }
                }
            }
            List<Integer> elegidos = new ArrayList<>();
            for (ServicioCatalogo s : seleccion) {
                elegidos.add(s.getId());
            }
            try (PreparedStatement del = cn.prepareStatement("DELETE FROM reserva_servicio WHERE id_reserva = ? AND id_servicio = ?")) {
                for (Integer id : actuales.keySet()) {
                    if (!elegidos.contains(id)) {
                        del.setString(1, idReserva);
                        del.setInt(2, id);
                        del.executeUpdate();
                    }
                }
            }
            try (PreparedStatement ins = cn.prepareStatement(
                    "INSERT INTO reserva_servicio (id_reserva, id_servicio, precio_aplicado) VALUES (?, ?, ?)")) {
                for (ServicioCatalogo s : seleccion) {
                    if (!actuales.containsKey(s.getId())) {
                        ins.setString(1, idReserva);
                        ins.setInt(2, s.getId());
                        ins.setBigDecimal(3, BigDecimal.valueOf(s.getPrecio()));
                        ins.executeUpdate();
                    }
                }
            }
            cn.commit();
        } catch (SQLException | RuntimeException e) {
            AccesoDB.rollbackSilencioso(cn);
            if (e instanceof SQLException) {
                throw AccesoDB.error("No se pudieron contratar los servicios", (SQLException) e);
            }
            throw (RuntimeException) e;
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    private static ServicioCatalogo mapear(ResultSet rs) throws SQLException {
        return new ServicioCatalogo(rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getBigDecimal(4).doubleValue(), rs.getBoolean(5));
    }

    private static void validar(String codigo, String nombre, double precio) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El código y el nombre del servicio son obligatorios.");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
    }
}
