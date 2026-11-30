package hotel.adapter;

import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;

/** Cliente del Adapter: cobra reservas usando solo ProcesadorPago; el medio de pago se puede cambiar. */
public class ServicioCobros {

    private ProcesadorPago procesador;

    public ServicioCobros(ProcesadorPago procesador) {
        this.procesador = validar(procesador);
    }

    public void setProcesador(ProcesadorPago procesador) {
        this.procesador = validar(procesador);
    }

    public ResultadoPago cobrarReserva(Reserva r, double monto) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto a cobrar debe ser mayor a 0.");
        }
        return procesador.pagar(monto, r.getId());
    }

    /** Medio de pago activo (TARJETA o BILLETERA). */
    public String getMedio() {
        return procesador.getMedio();
    }

    private static ProcesadorPago validar(ProcesadorPago procesador) {
        if (procesador == null) {
            throw new IllegalArgumentException("El procesador de pago es obligatorio.");
        }
        return procesador;
    }
}
