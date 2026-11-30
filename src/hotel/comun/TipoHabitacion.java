package hotel.comun;

/** Tipo de habitación con su capacidad y tarifa por defecto (tabla tipos_habitacion). */
public class TipoHabitacion {

    private final String nombre;
    private final int capacidad;
    private final double precioBase;

    public TipoHabitacion(String nombre, int capacidad, double precioBase) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.precioBase = precioBase;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
