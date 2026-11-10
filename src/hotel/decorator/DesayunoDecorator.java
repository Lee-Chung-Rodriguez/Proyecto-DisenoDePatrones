package hotel.decorator;

/** Decorator (ConcreteDecorator): suma desayuno; costo fijo por estadía. */
public class DesayunoDecorator extends ServicioDecorator {

    private static final double COSTO = 30.0;

    public DesayunoDecorator(ServicioHospedaje servicio) {
        super(servicio);
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + Desayuno";
    }

    @Override
    public double getCosto() {
        return super.getCosto() + COSTO;
    }
}
