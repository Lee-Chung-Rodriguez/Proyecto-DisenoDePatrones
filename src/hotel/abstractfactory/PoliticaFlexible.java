package hotel.abstractfactory;

/** 2 días o más: sin penalidad; menos de 2 días: 20 %. */
public class PoliticaFlexible implements PoliticaCancelacion {

    @Override
    public double calcularPenalidad(double montoTotal, int diasAnticipacion) {
        if (montoTotal < 0 || diasAnticipacion < 0) {
            throw new IllegalArgumentException("El monto y los días de anticipación no pueden ser negativos.");
        }
        double porcentaje = diasAnticipacion >= 2 ? 0.0 : 0.20;
        return Math.round(montoTotal * porcentaje * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return "Cancelación flexible";
    }
}
