package hotel.abstractfactory;

/** Retiene el 100 % del monto. */
public class PoliticaNoReembolsable implements PoliticaCancelacion {

    @Override
    public double calcularPenalidad(double montoTotal, int diasAnticipacion) {
        validar(montoTotal, diasAnticipacion);
        return Math.round(montoTotal * 100.0) / 100.0;
    }

    private static void validar(double montoTotal, int diasAnticipacion) {
        if (montoTotal < 0 || diasAnticipacion < 0) {
            throw new IllegalArgumentException("El monto y los días de anticipación no pueden ser negativos.");
        }
    }

    @Override
    public String toString() {
        return "No reembolsable";
    }
}
