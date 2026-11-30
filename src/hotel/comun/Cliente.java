package hotel.comun;

/** Huésped o empresa que realiza una reserva. */
public class Cliente {

    private final String id;
    private final String nombre;
    private final boolean corporativo;

    public Cliente(String id, String nombre, boolean corporativo) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del cliente es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        this.id = id;
        this.nombre = nombre;
        this.corporativo = corporativo;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esCorporativo() {
        return corporativo;
    }

    @Override
    public String toString() {
        return nombre + (corporativo ? " (corporativo)" : "");
    }
}
