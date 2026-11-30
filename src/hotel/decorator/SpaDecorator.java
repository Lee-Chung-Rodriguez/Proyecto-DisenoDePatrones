package hotel.decorator;

/** Decorator (ConcreteDecorator): suma spa; costo por estadía tomado de MySQL. */
public class SpaDecorator extends ServicioDecorator {

    private final double costo;

    /** El costo viene de la tabla servicios de MySQL. */
    public SpaDecorator(ServicioHospedaje servicio, double costo) {
        super(servicio);
        if (costo < 0) {
            throw new IllegalArgumentException("El costo del servicio no puede ser negativo.");
        }
        this.costo = costo;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Spa";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + costo;
    }
}
