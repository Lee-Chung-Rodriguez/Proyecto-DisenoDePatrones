package hotel.solid.isp;

import hotel.comun.Factura;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;

/** ISP: interfaz solo para la salida de huéspedes; registra pago, salida y factura como una sola operación. */
public interface CheckOut {

    Factura registrarSalida(Reserva r, ResultadoPago pago, String medio, Liquidacion liquidacion);
}
