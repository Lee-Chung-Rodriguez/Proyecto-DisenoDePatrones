package hotel.seguridad;

/** El usuario autenticado intentó una operación que su perfil no permite. */
public class PermisoDenegadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PermisoDenegadoException(Permiso permiso) {
        super("Permiso denegado: su perfil no tiene autorización para esta operación (" + permiso + ").");
    }
}
