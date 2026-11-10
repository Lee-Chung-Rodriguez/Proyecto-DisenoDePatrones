package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Recargo del 30 % sobre el precio base en temporada alta. */
public class PrecioTemporadaAlta implements ReglaPrecio {

    public static final double RECARGO = 0.30;

    @Override
    public double calcularPrecio(Habitacion h, Cliente c) {
        return h.getPrecioBase() * (1 + RECARGO);
    }
}
