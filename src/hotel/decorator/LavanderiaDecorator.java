package hotel.decorator;

/** Decorator (ConcreteDecorator): suma lavandería; costo por estadía tomado de MySQL. */
public class LavanderiaDecorator extends ServicioDecorator {

    private final double costo;

    /** El costo viene de la tabla servicios de MySQL. */
    public LavanderiaDecorator(ServicioHospedaje servicio, double costo) {
        super(servicio);
        if (costo < 0) {
            throw new IllegalArgumentException("El costo del servicio no puede ser negativo.");
        }
        this.costo = costo;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Lavandería";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + costo;
    }
}
