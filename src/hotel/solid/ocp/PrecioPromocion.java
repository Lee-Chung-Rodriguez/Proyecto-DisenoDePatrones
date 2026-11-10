package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Promoción vigente: 10 % de descuento sobre el precio base. */
public class PrecioPromocion implements ReglaPrecio {

    public static final double DESCUENTO = 0.10;

    @Override
    public double calcularPrecio(Habitacion h, Cliente c) {
        return h.getPrecioBase() * (1 - DESCUENTO);
    }
}
