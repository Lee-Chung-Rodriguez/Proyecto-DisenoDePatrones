package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/**
 * OCP: una tarifa nueva se agrega con otra ReglaPrecio, sin modificar
 * esta calculadora.
 */
public class CalculadoraTarifa {

    private ReglaPrecio regla;

    /** Sin regla especial se cobra el precio base. */
    public CalculadoraTarifa() {
        this((h, c) -> h.getPrecioBase());
    }

    public CalculadoraTarifa(ReglaPrecio regla) {
        this.regla = validar(regla);
    }

    public void setRegla(ReglaPrecio regla) {
        this.regla = validar(regla);
    }

    private static ReglaPrecio validar(ReglaPrecio regla) {
        if (regla == null) {
            throw new IllegalArgumentException("La regla de precio es obligatoria.");
        }
        return regla;
    }

    /** Precio por noche según la regla activa. */
    public double calcular(Habitacion h, Cliente c) {
        return regla.calcularPrecio(h, c);
    }
}
