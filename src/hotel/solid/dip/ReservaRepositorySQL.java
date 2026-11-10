package hotel.solid.dip;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.HabitacionFamiliar;
import hotel.comun.HabitacionSimple;
import hotel.comun.Reserva;
import hotel.comun.Suite;
import hotel.database.AccesoDB;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Implementación de ReservaRepository sobre MySQL, con el mismo estilo de los
 * DAO de AppEmpresa: AccesoDB.getConnection(), transacción manual y
 * procedimientos almacenados (sp_*) invocados con CallableStatement.
 * La base se crea con sql/hotel_hospedaje.sql.
 */
public class ReservaRepositorySQL implements ReservaRepository {

    @Override
    public void guardar(Reserva r) {
        Connection cn = null;
        CallableStatement cs;
        String sp;
        try {
            cn = AccesoDB.getConnection();
            //activar el inicio de la transaccion
            cn.setAutoCommit(false);

            Cliente c = r.getCliente();
            sp = "{call sp_Cliente_Guardar(?,?,?)}";
            cs = cn.prepareCall(sp);
            cs.setString(1, c.getId());
            cs.setString(2, c.getNombre());
            cs.setBoolean(3, c.esCorporativo());
            cs.executeUpdate();
            cs.close();

            Habitacion h = r.getHabitacion();
            sp = "{call sp_Habitacion_Guardar(?,?,?,?,?)}";
            cs = cn.prepareCall(sp);
            cs.setString(1, h.getCodigo());
            cs.setString(2, h.getTipo());
            cs.setInt(3, h.getPiso());
            cs.setInt(4, h.getCapacidad());
            cs.setBigDecimal(5, BigDecimal.valueOf(h.getPrecioBase()));
            cs.executeUpdate();
            cs.close();

            sp = "{call sp_Reserva_Guardar(?,?,?,?,?,?,?)}";
            cs = cn.prepareCall(sp);
            cs.setString(1, r.getId());
            cs.setString(2, c.getId());
            cs.setString(3, h.getCodigo());
            cs.setDate(4, Date.valueOf(r.getFechaEntrada()));
            cs.setDate(5, Date.valueOf(r.getFechaSalida()));
            cs.setInt(6, r.getNumeroHuespedes());
            cs.setString(7, r.getSolicitudEspecial());
            cs.executeUpdate();
            cs.close();

            cn.commit();//confirma que la transaccion se realizo ok
        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (cn != null) {
                    cn.rollback();
                }
            } catch (Exception e1) {
            }
            throw new IllegalStateException("No se pudo guardar la reserva en MySQL: " + e.getMessage(), e);
        } finally {
            cerrar(cn);
        }
    }

    @Override
    public Reserva buscar(String id) {
        Connection cn = null;
        PreparedStatement ps;
        ResultSet rs;
        Reserva r = null;
        try {
            cn = AccesoDB.getConnection();
            String sql = "select r.idreserva, r.fechaentrada, r.fechasalida, r.numerohuespedes, "
                    + "r.solicitudespecial, c.idcliente, c.nombre, c.corporativo, "
                    + "h.codigo, h.tipo, h.piso "
                    + "from reservas r "
                    + "join clientes c on c.idcliente = r.idcliente "
                    + "join habitaciones h on h.codigo = r.codigohabitacion "
                    + "where r.idreserva=?";
            ps = cn.prepareStatement(sql);
            ps.setString(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("idcliente"),
                        rs.getString("nombre"), rs.getBoolean("corporativo"));
                Habitacion habitacion = reconstruirHabitacion(
                        rs.getString("tipo"), rs.getString("codigo"), rs.getInt("piso"));
                r = new Reserva(rs.getString("idreserva"), cliente, habitacion,
                        rs.getDate("fechaentrada").toLocalDate(),
                        rs.getDate("fechasalida").toLocalDate(),
                        rs.getInt("numerohuespedes"), rs.getString("solicitudespecial"));
            }
            rs.close();
            ps.close();
        } catch (SQLException | ClassNotFoundException e) {
            throw new IllegalStateException("No se pudo consultar la reserva en MySQL: " + e.getMessage(), e);
        } finally {
            cerrar(cn);
        }
        return r;
    }

    /** Capacidad y precio provienen de cada subclase, por eso solo se necesita el tipo. */
    private Habitacion reconstruirHabitacion(String tipo, String codigo, int piso) {
        switch (tipo) {
            case Suite.TIPO:
                return new Suite(codigo, piso);
            case HabitacionFamiliar.TIPO:
                return new HabitacionFamiliar(codigo, piso);
            case HabitacionSimple.TIPO:
                return new HabitacionSimple(codigo, piso);
            default:
                throw new IllegalStateException("Tipo de habitación desconocido en la base: " + tipo);
        }
    }

    private void cerrar(Connection cn) {
        try {
            if (cn != null) {
                cn.close();
            }
        } catch (SQLException e) {
        }
    }
}
