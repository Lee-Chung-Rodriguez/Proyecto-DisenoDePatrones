package hotel.solid.isp;

import hotel.comun.Cliente;

/** ISP: interfaz solo para la salida de huéspedes. */
public interface CheckOut {

    void registrarSalida(Cliente c);
}
