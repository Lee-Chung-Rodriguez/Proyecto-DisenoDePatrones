package hotel.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Composite: área del hotel (hotel, piso, ala) que contiene habitaciones u otras áreas; los totales se calculan recursivamente. */
public class AreaHotel implements ComponenteHotel {

    private final String nombre;
    private final List<ComponenteHotel> hijos = new ArrayList<>();

    public AreaHotel(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del área es obligatorio.");
        }
        this.nombre = nombre;
    }

    public void agregar(ComponenteHotel c) {
        if (c == null) {
            throw new IllegalArgumentException("El componente es obligatorio.");
        }
        if (c == this) {
            throw new IllegalArgumentException("Un área no puede contenerse a sí misma.");
        }
        hijos.add(c);
    }

    public void quitar(ComponenteHotel c) {
        hijos.remove(c);
    }

    public List<ComponenteHotel> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int contarHabitaciones() {
        int total = 0;
        for (ComponenteHotel h : hijos) {
            total += h.contarHabitaciones();
        }
        return total;
    }

    @Override
    public int calcularCapacidad() {
        int total = 0;
        for (ComponenteHotel h : hijos) {
            total += h.calcularCapacidad();
        }
        return total;
    }

    @Override
    public double calcularIngresoPotencial() {
        double total = 0;
        for (ComponenteHotel h : hijos) {
            total += h.calcularIngresoPotencial();
        }
        return total;
    }

    @Override
    public void mostrarEstructura(int nivel) {
        System.out.print(describirEstructura(nivel));
    }

    @Override
    public String describirEstructura(int nivel) {
        StringBuilder sb = new StringBuilder();
        sb.append("  ".repeat(nivel)).append("+ ").append(nombre)
                .append(" [").append(contarHabitaciones()).append(" hab., capacidad ")
                .append(calcularCapacidad()).append("]\n");
        for (ComponenteHotel h : hijos) {
            sb.append(h.describirEstructura(nivel + 1));
        }
        return sb.toString();
    }
}
