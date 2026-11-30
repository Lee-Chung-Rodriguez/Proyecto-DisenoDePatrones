package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Regla de precio: 10 % de descuento por promoción. */
public class PrecioPromocion implements ReglaPrecio {

    public static final double DESCUENTO = 0.10;

    @Override
    public double calcularPrecio(Habitacion h, Cliente c) {
        return h.getPrecioBase() * (1 - DESCUENTO);
    }
}
