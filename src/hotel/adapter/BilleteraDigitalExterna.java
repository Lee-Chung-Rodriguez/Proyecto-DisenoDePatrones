package hotel.adapter;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adapter (Adaptee): billetera digital externa simulada; no se modifica.
 * Transfiere soles a un celular y responde con texto: "OK-n" o "ERROR-CELULAR", "ERROR-MONTO", "ERROR-LIMITE".
 * El límite por operación es S/ 2000.
 */
public class BilleteraDigitalExterna {

    public static final double LIMITE = 2000.0;

    private static final AtomicInteger OPERACIONES = new AtomicInteger(1000);

    public String transferir(String celular, double soles) {
        if (celular == null || !celular.matches("9\\d{8}")) {
            return "ERROR-CELULAR";
        }
        if (soles <= 0) {
            return "ERROR-MONTO";
        }
        if (soles > LIMITE) {
            return "ERROR-LIMITE";
        }
        return "OK-" + OPERACIONES.incrementAndGet();
    }
}
