package hotel.decorator;

/** Decorator (ConcreteDecorator): suma estacionamiento; costo fijo por estadía. */
public class EstacionamientoDecorator extends ServicioDecorator {

    private static final double COSTO = 40.0;

    public EstacionamientoDecorator(ServicioHospedaje servicio) {
        super(servicio);
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Estacionamiento";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + COSTO;
    }
}
