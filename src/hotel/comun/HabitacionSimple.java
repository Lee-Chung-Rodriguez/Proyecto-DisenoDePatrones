package hotel.comun;

/** Habitación estándar de menor costo. */
public class HabitacionSimple extends Habitacion {

    public static final String TIPO = "Simple";
    public static final int CAPACIDAD = 2;
    public static final double PRECIO_BASE = 120.00;

    public HabitacionSimple(String codigo, int piso) {
        super(codigo, TIPO, piso, CAPACIDAD, PRECIO_BASE);
    }
}
