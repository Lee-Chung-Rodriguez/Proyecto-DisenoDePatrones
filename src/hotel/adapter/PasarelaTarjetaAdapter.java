package hotel.adapter;

import hotel.comun.ResultadoPago;

/** Adapter: convierte soles a céntimos y el código entero de la pasarela a ResultadoPago. */
public class PasarelaTarjetaAdapter implements ProcesadorPago {

    private final PasarelaTarjetaExterna pasarela;
    private final String tokenTarjeta;

    public PasarelaTarjetaAdapter(PasarelaTarjetaExterna pasarela, String tokenTarjeta) {
        if (pasarela == null) {
            throw new IllegalArgumentException("La pasarela es obligatoria.");
        }
        this.pasarela = pasarela;
        this.tokenTarjeta = tokenTarjeta;
    }

    @Override
    public String getMedio() {
        return "TARJETA";
    }

    @Override
    public ResultadoPago pagar(double monto, String referencia) {
        long centimos = Math.round(monto * 100);
        switch (pasarela.cobrarEnCentimos(tokenTarjeta, centimos)) {
            case 0:
                return new ResultadoPago(true, "TJ-" + referencia, "Pago aprobado con tarjeta");
            case 1:
                return new ResultadoPago(false, "", "Tarjeta rechazada");
            case 2:
                return new ResultadoPago(false, "", "Token de tarjeta inválido");
            case 3:
                return new ResultadoPago(false, "", "Monto inválido");
            default:
                return new ResultadoPago(false, "", "Respuesta desconocida de la pasarela");
        }
    }
}
