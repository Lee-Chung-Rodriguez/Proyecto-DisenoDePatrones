package hotel.comun;

import java.util.Locale;

/** Servicio extra del catálogo (fila de la tabla servicios). */
public class ServicioCatalogo {

    private final int id;
    private final String codigo;
    private final String nombre;
    private final double precio;
    private final boolean activo;

    public ServicioCatalogo(int id, String codigo, String nombre, double precio, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (S/ %.2f)%s", nombre, precio, activo ? "" : " [inactivo]");
    }
}
