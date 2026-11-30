package hotel.repositorio;

import hotel.comun.Cliente;
import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla clientes. */
public class ClienteRepositorio {

    private final Usuario usuario;

    public ClienteRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Inserta o actualiza el cliente dentro de la transacción del llamador (la conexión no se cierra aquí). */
    public void guardar(Connection cn, Cliente c) throws SQLException {
        usuario.exigir(Permiso.CLIENTE_GESTIONAR);
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO clientes (id_cliente, nombre, corporativo) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), corporativo = VALUES(corporativo)")) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getNombre());
            ps.setBoolean(3, c.esCorporativo());
            ps.executeUpdate();
        }
    }

    public Cliente buscar(String id) {
        usuario.exigir(Permiso.CLIENTE_VER);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT id_cliente, nombre, corporativo FROM clientes WHERE id_cliente = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Cliente(rs.getString(1), rs.getString(2), rs.getBoolean(3)) : null;
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo consultar el cliente", e);
        }
    }

    public List<Cliente> listar() {
        usuario.exigir(Permiso.CLIENTE_VER);
        List<Cliente> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT id_cliente, nombre, corporativo FROM clientes ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString(1), rs.getString(2), rs.getBoolean(3)));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar los clientes", e);
        }
    }
}
