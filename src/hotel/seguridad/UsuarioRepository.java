package hotel.seguridad;

/** Abstracción del acceso a usuarios; la única implementación valida contra MySQL. */
public interface UsuarioRepository {

    /**
     * @return el usuario (con sus permisos) si las credenciales son correctas y la cuenta está activa; null si no.
     * @throws hotel.database.ErrorPersistencia si MySQL no está disponible.
     */
    Usuario validar(String usuario, String clave);
}
