package hotel.decorator;

/** Decorator: envuelve un ServicioHospedaje; por defecto delega en él y cada decorador concreto suma lo suyo. */
public abstract class ServicioDecorator implements ServicioHospedaje {

    protected final ServicioHospedaje servicio;

    protected ServicioDecorator(ServicioHospedaje servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio a decorar es obligatorio.");
        }
        this.servicio = servicio;
    }

    @Override
    public String getDescripcion() {
        return servicio.getDescripcion();
    }

    @Override
    public double getCosto() {
        return servicio.getCosto();
    }
}
