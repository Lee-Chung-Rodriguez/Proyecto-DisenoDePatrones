package hotel.comun;

/** Habitación para grupos o familias. */
public class HabitacionFamiliar extends Habitacion {

    public static final String TIPO = "Familiar";
    public static final int CAPACIDAD = 5;
    public static final double PRECIO_BASE = 260.00;

    public HabitacionFamiliar(String codigo, int piso) {
        super(codigo, TIPO, piso, CAPACIDAD, PRECIO_BASE);
    }

    /** Habitación leída de MySQL: capacidad, tarifa y estado vienen de la base. */
    public HabitacionFamiliar(String codigo, int piso, int capacidad, double precioBase, String estado) {
        super(codigo, TIPO, piso, capacidad, precioBase, estado);
    }
}
