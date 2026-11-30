package hotel.comun;

import java.util.Locale;

/** Factura emitida al hacer check-out (se guarda en la tabla facturas). */
public class Factura {

    private final String numero;
    private final String idReserva;
    private final Liquidacion liquidacion;
    private final String emitidaEn;

    public Factura(String numero, String idReserva, Liquidacion liquidacion, String emitidaEn) {
        this.numero = numero;
        this.idReserva = idReserva;
        this.liquidacion = liquidacion;
        this.emitidaEn = emitidaEn == null ? "" : emitidaEn;
    }

    public String getNumero() {
        return numero;
    }

    public String getIdReserva() {
        return idReserva;
    }

    public Liquidacion getLiquidacion() {
        return liquidacion;
    }

    public String getEmitidaEn() {
        return emitidaEn;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | Reserva %s | Subtotal S/ %.2f | IGV S/ %.2f | Total S/ %.2f | %s",
                numero, idReserva, liquidacion.getSubtotal(), liquidacion.getIgv(), liquidacion.getTotal(), emitidaEn);
    }
}
