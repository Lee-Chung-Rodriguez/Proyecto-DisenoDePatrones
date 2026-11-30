package hotel.decorator;

/** Decorator (ConcreteDecorator): cualquier servicio creado por el administrador en la tabla servicios. */
public class ServicioExtraDecorator extends ServicioDecorator {

    private final String nombre;
    private final double costo;

    public ServicioExtraDecorator(ServicioHospedaje servicio, String nombre, double costo) {
        super(servicio);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del servicio es obligatorio.");
        }
        if (costo < 0) {
            throw new IllegalArgumentException("El costo del servicio no puede ser negativo.");
        }
        this.nombre = nombre;
        this.costo = costo;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " + " + nombre;
    }

    @Override
    public double getCosto() {
        return super.getCosto() + costo;
    }
}
