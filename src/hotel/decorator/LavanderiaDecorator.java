package hotel.decorator;

/** Decorator (ConcreteDecorator): suma lavandería; costo fijo por estadía. */
public class LavanderiaDecorator extends ServicioDecorator {

    private static final double COSTO = 35.0;

    public LavanderiaDecorator(ServicioHospedaje servicio) {
        super(servicio);
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Lavandería";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + COSTO;
    }
}
