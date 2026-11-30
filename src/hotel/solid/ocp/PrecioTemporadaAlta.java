package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** Regla de precio: recargo del 30 % en temporada alta. */
public class PrecioTemporadaAlta implements ReglaPrecio {

    public static final double RECARGO = 0.30;

    @Override
    public double calcularPrecio(Habitacion h, Cliente c) {
        return h.getPrecioBase() * (1 + RECARGO);
    }
}
