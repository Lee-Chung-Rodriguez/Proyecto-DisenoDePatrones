package hotel.solid.isp;

import hotel.comun.Reserva;

/** ISP: interfaz solo para el ingreso de huéspedes. */
public interface CheckIn {

    void registrarEntrada(Reserva r);
}
