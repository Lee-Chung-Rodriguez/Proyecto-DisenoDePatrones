package hotel.comun;

/** Habitación de categoría alta. */
public class Suite extends Habitacion {

    public static final String TIPO = "Suite";
    public static final int CAPACIDAD = 3;
    public static final double PRECIO_BASE = 450.00;

    public Suite(String codigo, int piso) {
        super(codigo, TIPO, piso, CAPACIDAD, PRECIO_BASE);
    }

    /** Habitación leída de MySQL: capacidad, tarifa y estado vienen de la base. */
    public Suite(String codigo, int piso, int capacidad, double precioBase, String estado) {
        super(codigo, TIPO, piso, capacidad, precioBase, estado);
    }
}
