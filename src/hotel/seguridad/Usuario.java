package hotel.seguridad;

/** Usuario que inicia sesión en el sistema. */
public class Usuario {

    private final String usuario;
    private final String nombre;
    private final String rol;

    public Usuario(String usuario, String nombre, String rol) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.rol = rol;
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
}
