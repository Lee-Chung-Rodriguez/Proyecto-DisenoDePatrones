package hotel.decorator;

/** Decorator (ConcreteDecorator): suma spa; costo fijo por estadía. */
public class SpaDecorator extends ServicioDecorator {

    private static final double COSTO = 120.0;

    public SpaDecorator(ServicioHospedaje servicio) {
        super(servicio);
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Spa";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + COSTO;
    }
}
