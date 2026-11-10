package hotel.comun;

/** Habitación de categoría alta: mayor precio y espacio. */
public class Suite extends Habitacion {

    public static final String TIPO = "Suite";
    public static final int CAPACIDAD = 3;
    public static final double PRECIO_BASE = 450.00;

    public Suite(String codigo, int piso) {
        super(codigo, TIPO, piso, CAPACIDAD, PRECIO_BASE);
    }
}
