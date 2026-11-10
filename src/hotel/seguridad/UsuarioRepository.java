package hotel.seguridad;

/** Abstracción del acceso a usuarios; el login no sabe si se valida en memoria o en MySQL. */
public interface UsuarioRepository {

    /** @return el usuario si las credenciales son correctas, o null si no. */
    Usuario validar(String usuario, String clave);
}
