package hotel.adapter;

import hotel.comun.ResultadoPago;

/** Adapter: traduce la respuesta de texto de la billetera a ResultadoPago. */
public class BilleteraDigitalAdapter implements ProcesadorPago {

    private final BilleteraDigitalExterna billetera;
    private final String celular;

    public BilleteraDigitalAdapter(BilleteraDigitalExterna billetera, String celular) {
        if (billetera == null) {
            throw new IllegalArgumentException("La billetera es obligatoria.");
        }
        this.billetera = billetera;
        this.celular = celular;
    }

    @Override
    public String getMedio() {
        return "BILLETERA";
    }

    @Override
    public ResultadoPago pagar(double monto, String referencia) {
        String respuesta = billetera.transferir(celular, monto);
        if (respuesta.startsWith("OK-")) {
            return new ResultadoPago(true, respuesta, "Pago aprobado con billetera digital");
        }
        switch (respuesta) {
            case "ERROR-CELULAR":
                return new ResultadoPago(false, "", "Número de celular inválido");
            case "ERROR-MONTO":
                return new ResultadoPago(false, "", "Monto inválido");
            case "ERROR-LIMITE":
                return new ResultadoPago(false, "", "El monto supera el límite de S/ "
                        + (int) BilleteraDigitalExterna.LIMITE + " de la billetera");
            default:
                return new ResultadoPago(false, "", "Respuesta desconocida de la billetera");
        }
    }
}
