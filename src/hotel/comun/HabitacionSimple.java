package hotel.comun;

/** Habitación estándar de menor costo. */
public class HabitacionSimple extends Habitacion {

    public static final String TIPO = "Simple";
    public static final int CAPACIDAD = 2;
    public static final double PRECIO_BASE = 120.00;

    public HabitacionSimple(String codigo, int piso) {
        super(codigo, TIPO, piso, CAPACIDAD, PRECIO_BASE);
    }

    /** Habitación leída de MySQL: capacidad, tarifa y estado vienen de la base. */
    public HabitacionSimple(String codigo, int piso, int capacidad, double precioBase, String estado) {
        super(codigo, TIPO, piso, capacidad, precioBase, estado);
    }
}
