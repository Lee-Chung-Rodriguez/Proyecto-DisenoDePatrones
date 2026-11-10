package hotel.solid.isp;

import hotel.comun.Reserva;

/** ISP: interfaz pequeña, solo la emisión de facturas. */
public interface Facturacion {

    void generarFactura(Reserva r);
}
