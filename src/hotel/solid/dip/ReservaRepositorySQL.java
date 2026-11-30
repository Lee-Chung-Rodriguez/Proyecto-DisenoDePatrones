package hotel.solid.dip;

import hotel.comun.Cliente;
import hotel.comun.Factura;
import hotel.comun.Habitacion;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.database.AccesoDB;
import hotel.repositorio.ClienteRepositorio;
import hotel.repositorio.HabitacionRepositorio;
import hotel.repositorio.PagoRepositorio;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio MySQL de reservas. Las operaciones que afectan varias tablas (crear con cliente, check-in,
 * check-out con pago y factura) se ejecutan en una transacción y mediante los procedimientos almacenados
 * de sql/hotel_hospedaje.sql, que además validan disponibilidad y permisos en la propia base.
 */
public class ReservaRepositorySQL implements ReservaRepository {

    private static final String SELECT = "SELECT r.id_reserva, r.fecha_entrada, r.fecha_salida, r.num_huespedes, "
            + "r.solicitud_especial, r.estado AS estado_reserva, c.id_cliente, c.nombre AS nombre_cliente, c.corporativo, "
            + "h.codigo, t.nombre AS tipo, h.piso, h.capacidad, h.precio_base, h.estado "
            + "FROM reservas r JOIN clientes c ON c.id_cliente = r.id_cliente "
            + "JOIN habitaciones h ON h.codigo = r.codigo_habitacion "
            + "JOIN tipos_habitacion t ON t.id_tipo = h.id_tipo ";

    private final Usuario usuario;
    private final ClienteRepositorio clientes;

    public ReservaRepositorySQL(Usuario usuario, ClienteRepositorio clientes) {
        this.usuario = usuario;
        this.clientes = clientes;
    }

    @Override
    public Reserva guardar(Reserva r) {
        usuario.exigir(Permiso.RESERVA_CREAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            clientes.guardar(cn, r.getCliente());
            String id;
            try (CallableStatement cs = cn.prepareCall("{call sp_Reserva_Crear(?,?,?,?,?,?,?,?)}")) {
                cs.setInt(1, usuario.getId());
                cs.setString(2, r.getCliente().getId());
                cs.setString(3, r.getHabitacion().getCodigo());
                cs.setDate(4, Date.valueOf(r.getFechaEntrada()));
                cs.setDate(5, Date.valueOf(r.getFechaSalida()));
                cs.setInt(6, r.getNumeroHuespedes());
                cs.setString(7, r.getSolicitudEspecial());
                cs.registerOutParameter(8, Types.VARCHAR);
                cs.execute();
                id = cs.getString(8);
            }
            cn.commit();
            return r.conId(id);
        } catch (SQLException e) {
            AccesoDB.rollbackSilencioso(cn);
            throw AccesoDB.error("No se pudo guardar la reserva", e);
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    @Override
    public Reserva buscar(String id) {
        usuario.exigir(Permiso.RESERVA_VER);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE r.id_reserva = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? reconstruir(rs) : null;
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo consultar la reserva", e);
        }
    }

    @Override
    public List<Reserva> listar() {
        usuario.exigir(Permiso.RESERVA_VER);
        List<Reserva> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT + "ORDER BY r.id_reserva DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruir(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar las reservas", e);
        }
    }

    @Override
    public void modificar(Reserva r) {
        usuario.exigir(Permiso.RESERVA_MODIFICAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            if (usuario.tiene(Permiso.CLIENTE_GESTIONAR)) {
                clientes.guardar(cn, r.getCliente());
            }
            try (CallableStatement cs = cn.prepareCall("{call sp_Reserva_Modificar(?,?,?,?,?,?,?)}")) {
                cs.setInt(1, usuario.getId());
                cs.setString(2, r.getId());
                cs.setString(3, r.getHabitacion().getCodigo());
                cs.setDate(4, Date.valueOf(r.getFechaEntrada()));
                cs.setDate(5, Date.valueOf(r.getFechaSalida()));
                cs.setInt(6, r.getNumeroHuespedes());
                cs.setString(7, r.getSolicitudEspecial());
                cs.execute();
            }
            cn.commit();
        } catch (SQLException e) {
            AccesoDB.rollbackSilencioso(cn);
            throw AccesoDB.error("No se pudo modificar la reserva", e);
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    @Override
    public void cancelar(String id) {
        usuario.exigir(Permiso.RESERVA_CANCELAR);
        ejecutar("{call sp_Reserva_Cancelar(?,?)}", id, "No se pudo cancelar la reserva");
    }

    @Override
    public void registrarEntrada(String id) {
        usuario.exigir(Permiso.CHECKIN_REGISTRAR);
        ejecutar("{call sp_Reserva_CheckIn(?,?)}", id, "No se pudo registrar el check-in");
    }

    @Override
    public Factura registrarSalida(String id, ResultadoPago pago, String medio, Liquidacion l) {
        usuario.exigir(Permiso.CHECKOUT_REGISTRAR);
        Connection cn = null;
        try {
            cn = AccesoDB.getConnection();
            cn.setAutoCommit(false);
            PagoRepositorio.insertar(cn, usuario.getId(), id, l.getTotal(), medio, pago);
            String numero;
            try (CallableStatement cs = cn.prepareCall("{call sp_Reserva_CheckOut(?,?,?,?,?,?)}")) {
                cs.setInt(1, usuario.getId());
                cs.setString(2, id);
                cs.setBigDecimal(3, BigDecimal.valueOf(l.getSubtotal()));
                cs.setBigDecimal(4, BigDecimal.valueOf(l.getIgv()));
                cs.setBigDecimal(5, BigDecimal.valueOf(l.getTotal()));
                cs.registerOutParameter(6, Types.VARCHAR);
                cs.execute();
                numero = cs.getString(6);
            }
            cn.commit();
            return new Factura(numero, id, l, "");
        } catch (SQLException e) {
            AccesoDB.rollbackSilencioso(cn);
            throw AccesoDB.error("No se pudo registrar el check-out", e);
        } finally {
            AccesoDB.cerrarSilencioso(cn);
        }
    }

    private void ejecutar(String llamada, String id, String contexto) {
        try (Connection cn = AccesoDB.getConnection();
             CallableStatement cs = cn.prepareCall(llamada)) {
            cs.setInt(1, usuario.getId());
            cs.setString(2, id);
            cs.execute();
        } catch (SQLException e) {
            throw AccesoDB.error(contexto, e);
        }
    }

    private Reserva reconstruir(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("id_cliente"), rs.getString("nombre_cliente"), rs.getBoolean("corporativo"));
        Habitacion habitacion = HabitacionRepositorio.reconstruir(rs);
        return new Reserva(rs.getString("id_reserva"), cliente, habitacion,
                rs.getDate("fecha_entrada").toLocalDate(), rs.getDate("fecha_salida").toLocalDate(),
                rs.getInt("num_huespedes"), rs.getString("solicitud_especial"), rs.getString("estado_reserva"));
    }
}
