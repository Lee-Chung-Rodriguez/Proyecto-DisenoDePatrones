package hotel.repositorio;

import hotel.comun.Habitacion;
import hotel.comun.HabitacionFamiliar;
import hotel.comun.HabitacionSimple;
import hotel.comun.Suite;
import hotel.comun.TipoHabitacion;
import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import hotel.factory.HabitacionFactory;
import hotel.factory.HabitacionFamiliarFactory;
import hotel.factory.HabitacionSimpleFactory;
import hotel.factory.SuiteFactory;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Acceso a habitaciones y tipos de habitación; las habitaciones se reconstruyen con el Factory Method de su tipo. */
public class HabitacionRepositorio {

    private static final Map<String, HabitacionFactory> FABRICAS = Map.of(
            HabitacionSimple.TIPO, new HabitacionSimpleFactory(),
            HabitacionFamiliar.TIPO, new HabitacionFamiliarFactory(),
            Suite.TIPO, new SuiteFactory());

    private static final String SELECT = "SELECT h.codigo, t.nombre AS tipo, h.piso, h.capacidad, h.precio_base, h.estado "
            + "FROM habitaciones h JOIN tipos_habitacion t ON t.id_tipo = h.id_tipo ";

    private final Usuario usuario;

    public HabitacionRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Fábrica del tipo indicado (la misma que usa MySQL al reconstruir). */
    public static HabitacionFactory fabricaDe(String tipo) {
        HabitacionFactory f = FABRICAS.get(tipo);
        if (f == null) {
            throw new IllegalArgumentException("Tipo de habitación desconocido: " + tipo);
        }
        return f;
    }

    public static Habitacion reconstruir(ResultSet rs) throws SQLException {
        return fabricaDe(rs.getString("tipo")).reconstruirHabitacion(rs.getString("codigo"), rs.getInt("piso"),
                rs.getInt("capacidad"), rs.getBigDecimal("precio_base").doubleValue(), rs.getString("estado"));
    }

    public List<Habitacion> listar() {
        usuario.exigir(Permiso.HABITACION_VER);
        List<Habitacion> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT + "ORDER BY h.piso, h.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruir(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar las habitaciones", e);
        }
    }

    public List<TipoHabitacion> listarTipos() {
        List<TipoHabitacion> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT nombre, capacidad, precio_base FROM tipos_habitacion ORDER BY precio_base");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new TipoHabitacion(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3).doubleValue()));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los tipos de habitación", e);
        }
    }

    public boolean existe(String codigo) {
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM habitaciones WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo consultar la habitación", e);
        }
    }

    /** Registra una habitación nueva; la capacidad la define su tipo y la tarifa es la indicada. */
    public Habitacion crear(String tipo, String codigo, int piso, double precioBase) {
        usuario.exigir(Permiso.HABITACION_GESTIONAR);
        Habitacion h = fabricaDe(tipo).registrarHabitacion(codigo, piso);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO habitaciones (codigo, id_tipo, piso, capacidad, precio_base) "
                     + "SELECT ?, id_tipo, ?, capacidad, ? FROM tipos_habitacion WHERE nombre = ?")) {
            ps.setString(1, h.getCodigo());
            ps.setInt(2, piso);
            ps.setBigDecimal(3, BigDecimal.valueOf(precioBase));
            ps.setString(4, tipo);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El tipo de habitación '" + tipo + "' no existe en la base de datos.");
            }
            return buscar(cn, h.getCodigo());
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo registrar la habitación", e);
        }
    }

    /** Modifica piso y tarifa de una habitación existente. */
    public void actualizar(String codigo, int piso, double precioBase) {
        usuario.exigir(Permiso.HABITACION_GESTIONAR);
        if (piso < 1 || precioBase <= 0) {
            throw new IllegalArgumentException("El piso debe ser >= 1 y la tarifa mayor a 0.");
        }
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE habitaciones SET piso = ?, precio_base = ? WHERE codigo = ?")) {
            ps.setInt(1, piso);
            ps.setBigDecimal(2, BigDecimal.valueOf(precioBase));
            ps.setString(3, codigo);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("La habitación " + codigo + " no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo actualizar la habitación", e);
        }
    }

    /** Cambio manual de estado; una habitación OCUPADA solo cambia con el check-out. */
    public void actualizarEstado(String codigo, String estado) {
        usuario.exigir(Permiso.HABITACION_ESTADO);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE habitaciones SET estado = ? WHERE codigo = ? AND estado <> 'OCUPADA'")) {
            ps.setString(1, estado);
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("La habitación " + codigo + " no existe o está OCUPADA (use el check-out).");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo actualizar el estado", e);
        }
    }

    public void eliminar(String codigo) {
        usuario.exigir(Permiso.HABITACION_GESTIONAR);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM habitaciones WHERE codigo = ?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("La habitación " + codigo + " no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo eliminar la habitación", e);
        }
    }

    private Habitacion buscar(Connection cn, String codigo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE h.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? reconstruir(rs) : null;
            }
        }
    }
}
