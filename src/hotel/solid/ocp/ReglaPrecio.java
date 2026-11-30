package hotel.solid.ocp;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;

/** OCP: una tarifa nueva se agrega implementando esta interfaz; calcula el precio por noche. */
public interface ReglaPrecio {

    double calcularPrecio(Habitacion h, Cliente c);
}
