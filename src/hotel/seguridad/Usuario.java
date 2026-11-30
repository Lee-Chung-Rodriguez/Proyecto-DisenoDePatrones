package hotel.seguridad;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/** Usuario autenticado, con el rol y los permisos que MySQL le asignó al iniciar sesión. */
public class Usuario {

    private final int id;
    private final String usuario;
    private final String nombre;
    private final String rol;
    private final Set<Permiso> permisos;

    public Usuario(int id, String usuario, String nombre, String rol, Collection<Permiso> permisos) {
        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.rol = rol;
        this.permisos = permisos.isEmpty() ? EnumSet.noneOf(Permiso.class) : EnumSet.copyOf(permisos);
    }

    public int getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public boolean tiene(Permiso permiso) {
        return permisos.contains(permiso);
    }

    /** Lanza PermisoDenegadoException si el perfil no incluye el permiso; las capas de servicio lo llaman antes de operar. */
    public void exigir(Permiso permiso) {
        if (!tiene(permiso)) {
            throw new PermisoDenegadoException(permiso);
        }
    }
}
