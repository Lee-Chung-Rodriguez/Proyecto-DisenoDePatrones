package hotel.database;

/**
 * Error de acceso a datos (conexión, SQL o regla validada por la base de datos).
 * Es no verificada para que la interfaz pueda mostrar el mensaje sin cerrar la aplicación.
 */
public class ErrorPersistencia extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErrorPersistencia(String mensaje) {
        super(mensaje);
    }

    public ErrorPersistencia(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
