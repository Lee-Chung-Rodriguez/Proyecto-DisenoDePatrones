package hotel.abstractfactory;

/** Producto abstracto: calcula la penalidad por cancelar según el monto y los días de anticipación. */
public interface PoliticaCancelacion {

    double calcularPenalidad(double montoTotal, int diasAnticipacion);
}
