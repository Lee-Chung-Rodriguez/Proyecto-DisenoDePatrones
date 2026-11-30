package hotel.prototype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Prototype: paquete de estadía clonable; clonar() copia también la lista de servicios. */
public final class PaqueteEstadia implements Prototipo<PaqueteEstadia> {

    private String nombre;
    private String tipoHabitacion;
    private int noches;
    private final List<String> serviciosIncluidos;
    private double descuento;

    public PaqueteEstadia(String nombre, String tipoHabitacion, int noches, double descuento) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del paquete es obligatorio.");
        }
        if (tipoHabitacion == null || tipoHabitacion.isBlank()) {
            throw new IllegalArgumentException("El tipo de habitación del paquete es obligatorio.");
        }
        this.nombre = nombre;
        this.tipoHabitacion = tipoHabitacion;
        this.serviciosIncluidos = new ArrayList<>();
        setNoches(noches);
        setDescuento(descuento);
    }

    private PaqueteEstadia(PaqueteEstadia origen) {
        this.nombre = origen.nombre;
        this.tipoHabitacion = origen.tipoHabitacion;
        this.noches = origen.noches;
        this.descuento = origen.descuento;
        this.serviciosIncluidos = new ArrayList<>(origen.serviciosIncluidos);
    }

    @Override
    public PaqueteEstadia clonar() {
        return new PaqueteEstadia(this);
    }

    public void agregarServicio(String s) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException("El servicio no puede estar vacío.");
        }
        if (!serviciosIncluidos.contains(s)) {
            serviciosIncluidos.add(s);
        }
    }

    public void setNoches(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("El paquete debe tener al menos 1 noche.");
        }
        this.noches = n;
    }

    /** El descuento es una fracción: 0.10 equivale a 10 %. */
    public void setDescuento(double d) {
        if (d < 0 || d > 1) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 1.");
        }
        this.descuento = d;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipoHabitacion() {
        return tipoHabitacion;
    }

    public int getNoches() {
        return noches;
    }

    public List<String> getServiciosIncluidos() {
        return Collections.unmodifiableList(serviciosIncluidos);
    }

    public double getDescuento() {
        return descuento;
    }

    @Override
    public String toString() {
        return nombre + " - " + tipoHabitacion + ", " + noches + " noches, servicios: "
                + serviciosIncluidos + ", descuento " + Math.round(descuento * 100) + " %";
    }
}
