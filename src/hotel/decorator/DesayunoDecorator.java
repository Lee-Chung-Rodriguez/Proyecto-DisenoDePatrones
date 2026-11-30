package hotel.decorator;

/** Decorator (ConcreteDecorator): suma desayuno; costo por estadía tomado de MySQL. */
public class DesayunoDecorator extends ServicioDecorator {

    private final double costo;

    /** El costo viene de la tabla servicios de MySQL. */
    public DesayunoDecorator(ServicioHospedaje servicio, double costo) {
        super(servicio);
        if (costo < 0) {
            throw new IllegalArgumentException("El costo del servicio no puede ser negativo.");
        }
        this.costo = costo;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Desayuno";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + costo;
    }
}
