package hotel.solid.isp;

import hotel.comun.Cliente;

/** ISP: interfaz solo para el ingreso de huéspedes. */
public interface CheckIn {

    void registrarEntrada(Cliente c);
}
