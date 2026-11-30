package hotel.abstractfactory;

/** 7 días o más: 25 %; de 3 a 6 días: 50 %; menos de 3 días: 100 %. */
public class PoliticaParcial implements PoliticaCancelacion {

    @Override
    public double calcularPenalidad(double montoTotal, int diasAnticipacion) {
        if (montoTotal < 0 || diasAnticipacion < 0) {
            throw new IllegalArgumentException("El monto y los días de anticipación no pueden ser negativos.");
        }
        double porcentaje;
        if (diasAnticipacion >= 7) {
            porcentaje = 0.25;
        } else if (diasAnticipacion >= 3) {
            porcentaje = 0.50;
        } else {
            porcentaje = 1.00;
        }
        return Math.round(montoTotal * porcentaje * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return "Cancelación parcial";
    }
}
