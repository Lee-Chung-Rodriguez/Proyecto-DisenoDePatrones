package hotel.repositorio;

import hotel.comun.Factura;
import hotel.comun.Liquidacion;
import hotel.comun.PagoRegistrado;
import hotel.comun.ResultadoPago;
import hotel.database.AccesoDB;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Pagos y facturas (tablas pagos y facturas). */
public class PagoRepositorio {

    private final Usuario usuario;

    public PagoRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Inserta un pago dentro de la transacción del llamador (la conexión no se cierra aquí). */
    public static void insertar(Connection cn, int idUsuario, String idReserva, double monto, String medio,
                                ResultadoPago r) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO pagos (id_reserva, monto, medio, estado, codigo_operacion, mensaje, id_usuario) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, idReserva);
            ps.setBigDecimal(2, BigDecimal.valueOf(monto));
            ps.setString(3, medio);
            ps.setString(4, r.isAprobado() ? "APROBADO" : "RECHAZADO");
            ps.setString(5, r.getCodigoOperacion());
            ps.setString(6, r.getMensaje());
            ps.setInt(7, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Registra el resultado de un cobro (aprobado o rechazado); no se puede cobrar una reserva cancelada. */
    public void registrar(String idReserva, double monto, String medio, ResultadoPago resultado) {
        usuario.exigir(Permiso.PAGO_REGISTRAR);
        try (Connection cn = AccesoDB.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement("SELECT estado FROM reservas WHERE id_reserva = ?")) {
                ps.setString(1, idReserva);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new hotel.database.ErrorPersistencia("La reserva " + idReserva + " no existe.");
                    }
                    if ("CANCELADA".equals(rs.getString(1))) {
                        throw new hotel.database.ErrorPersistencia("La reserva está CANCELADA; no admite cobros.");
                    }
                }
            }
            insertar(cn, usuario.getId(), idReserva, monto, medio, resultado);
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo registrar el pago", e);
        }
    }

    public List<PagoRegistrado> listarPagos() {
        usuario.exigir(Permiso.PAGO_VER);
        List<PagoRegistrado> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT p.id_pago, p.id_reserva, p.monto, p.medio, p.estado, p.codigo_operacion, p.mensaje, "
                     + "u.usuario, p.fecha_pago FROM pagos p JOIN usuarios u ON u.id_usuario = p.id_usuario "
                     + "ORDER BY p.id_pago DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new PagoRegistrado(rs.getLong(1), rs.getString(2), rs.getBigDecimal(3).doubleValue(),
                        rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                        String.valueOf(rs.getTimestamp(9)).substring(0, 16)));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los pagos", e);
        }
    }

    public Factura buscarFactura(String idReserva) {
        usuario.exigir(Permiso.PAGO_VER);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT numero, id_reserva, subtotal, igv, total, emitida_en FROM facturas WHERE id_reserva = ?")) {
            ps.setString(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Factura(rs.getString(1), rs.getString(2),
                        new Liquidacion(rs.getBigDecimal(3).doubleValue(), rs.getBigDecimal(4).doubleValue(),
                                rs.getBigDecimal(5).doubleValue()),
                        String.valueOf(rs.getTimestamp(6)).substring(0, 16));
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo consultar la factura", e);
        }
    }
}
