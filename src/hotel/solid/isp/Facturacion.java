package hotel.solid.isp;

import hotel.comun.Factura;
import hotel.comun.Reserva;

/** ISP: interfaz solo para consultar facturas (la factura se emite al registrar la salida). */
public interface Facturacion {

    /** @return la factura de la reserva o null si aún no se hizo el check-out. */
    Factura consultarFactura(Reserva r);
}
