package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** OCP: cada tarifa es una implementación de esta interfaz; calcula el precio por noche. */
public interface ReglaPrecio {

    double calcularPrecio(Habitacion h, Cliente c);
}
