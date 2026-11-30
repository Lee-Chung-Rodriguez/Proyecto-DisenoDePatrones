package hotel.composite;

import hotel.comun.Habitacion;

/** Composite (Leaf): una habitación dentro de la estructura del hotel. */
public class NodoHabitacion implements ComponenteHotel {

    private final Habitacion habitacion;

    public NodoHabitacion(Habitacion habitacion) {
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación es obligatoria.");
        }
        this.habitacion = habitacion;
    }

    @Override
    public String getNombre() {
        return habitacion.getTipo() + " " + habitacion.getCodigo();
    }

    @Override
    public int contarHabitaciones() {
        return 1;
    }

    @Override
    public int calcularCapacidad() {
        return habitacion.getCapacidad();
    }

    @Override
    public double calcularIngresoPotencial() {
        return habitacion.getPrecioBase();
    }

    @Override
    public void mostrarEstructura(int nivel) {
        System.out.print(describirEstructura(nivel));
    }

    @Override
    public String describirEstructura(int nivel) {
        return "  ".repeat(nivel) + "- " + getNombre() + " (capacidad " + habitacion.getCapacidad() + ")\n";
    }
}
