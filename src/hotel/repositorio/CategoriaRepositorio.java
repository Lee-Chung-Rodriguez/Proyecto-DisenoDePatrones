package hotel.repositorio;

import hotel.abstractfactory.CategoriaConfig;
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

/** Acceso a la tabla categorias (insumo del Abstract Factory). */
public class CategoriaRepositorio {

    private final Usuario usuario;

    public CategoriaRepositorio(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<CategoriaConfig> listar() {
        usuario.exigir(Permiso.CATEGORIA_VER);
        List<CategoriaConfig> lista = new ArrayList<>();
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT c.id_categoria, c.nombre, c.descripcion, t.nombre, c.kit, c.politica "
                     + "FROM categorias c JOIN tipos_habitacion t ON t.id_tipo = c.id_tipo ORDER BY c.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CategoriaConfig(rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6)));
            }
            return lista;
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudieron listar las categorías", e);
        }
    }

    public void crear(String nombre, String descripcion, String tipo, String kit, String politica) {
        usuario.exigir(Permiso.CATEGORIA_GESTIONAR);
        validar(nombre);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO categorias (nombre, descripcion, id_tipo, kit, politica) "
                     + "SELECT ?, ?, id_tipo, ?, ? FROM tipos_habitacion WHERE nombre = ?")) {
            ps.setString(1, nombre.trim());
            ps.setString(2, descripcion == null ? "" : descripcion.trim());
            ps.setString(3, kit);
            ps.setString(4, politica);
            ps.setString(5, tipo);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("El tipo de habitación '" + tipo + "' no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo registrar la categoría", e);
        }
    }

    public void actualizar(int id, String nombre, String descripcion, String tipo, String kit, String politica) {
        usuario.exigir(Permiso.CATEGORIA_GESTIONAR);
        validar(nombre);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE categorias SET nombre = ?, descripcion = ?, kit = ?, politica = ?, "
                     + "id_tipo = (SELECT id_tipo FROM tipos_habitacion WHERE nombre = ?) WHERE id_categoria = ?")) {
            ps.setString(1, nombre.trim());
            ps.setString(2, descripcion == null ? "" : descripcion.trim());
            ps.setString(3, kit);
            ps.setString(4, politica);
            ps.setString(5, tipo);
            ps.setInt(6, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("La categoría no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo actualizar la categoría", e);
        }
    }

    public void eliminar(int id) {
        usuario.exigir(Permiso.CATEGORIA_GESTIONAR);
        try (Connection cn = AccesoDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM categorias WHERE id_categoria = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorPersistencia("La categoría no existe.");
            }
        } catch (SQLException e) {
            throw AccesoDB.error("No se pudo eliminar la categoría", e);
        }
    }

    private static void validar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
    }
}
