package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Descuento del 15 % solo si el cliente es corporativo; si no, precio base. */
public class PrecioConvenioCorporativo implements ReglaPrecio {

    public static final double DESCUENTO = 0.15;

    @Override
    public double calcularPrecio(Habitacion h, Cliente c) {
        if (c != null && c.esCorporativo()) {
            return h.getPrecioBase() * (1 - DESCUENTO);
        }
        return h.getPrecioBase();
    }
}
