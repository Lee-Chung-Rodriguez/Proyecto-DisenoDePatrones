package hotel.solid.isp;

import hotel.comun.Cliente;

/**
 * ISP: interfaces pequeñas; cada clase implementa solo lo que usa.
 * Esta interfaz cubre únicamente la salida del huésped.
 */
public interface CheckOut {

    void registrarSalida(Cliente c);
}
