package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Regla de precio: 15 % de descuento solo a clientes corporativos. */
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
