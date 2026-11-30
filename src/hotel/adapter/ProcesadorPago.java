package hotel.adapter;

import hotel.comun.ResultadoPago;

/** Adapter (Target): interfaz de pago que usa el sistema, sin importar el proveedor. */
public interface ProcesadorPago {

    ResultadoPago pagar(double monto, String referencia);

    /** Medio de pago tal como se registra en MySQL: TARJETA o BILLETERA. */
    String getMedio();
}
