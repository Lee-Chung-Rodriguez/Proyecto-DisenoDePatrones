package hotel.comun;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Reserva de una habitación para un cliente.
 * Es inmutable; el patrón Builder (hotel.builder) la arma paso a paso
 * y valida los datos antes de invocar este constructor.
 */
public class Reserva {

    private final String id;
    private final Cliente cliente;
    private final Habitacion habitacion;
    private final LocalDate fechaEntrada;
    private final LocalDate fechaSalida;
    private final int numeroHuespedes;
    private final String solicitudEspecial;

    public Reserva(String id, Cliente cliente, Habitacion habitacion,
                   LocalDate fechaEntrada, LocalDate fechaSalida,
                   int numeroHuespedes, String solicitudEspecial) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id de la reserva es obligatorio.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("La reserva requiere un cliente.");
        }
        if (habitacion == null) {
            throw new IllegalArgumentException("La reserva requiere una habitación.");
        }
        if (fechaEntrada == null || fechaSalida == null) {
            throw new IllegalArgumentException("La reserva requiere fecha de entrada y de salida.");
        }
        if (!fechaSalida.isAfter(fechaEntrada)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la de entrada.");
        }
        if (numeroHuespedes < 1 || numeroHuespedes > habitacion.getCapacidad()) {
            throw new IllegalArgumentException("El número de huéspedes debe estar entre 1 y "
                    + habitacion.getCapacidad() + ".");
        }
        this.id = id;
        this.cliente = cliente;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.numeroHuespedes = numeroHuespedes;
        this.solicitudEspecial = solicitudEspecial == null ? "" : solicitudEspecial;
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public int getNumeroHuespedes() {
        return numeroHuespedes;
    }

    public String getSolicitudEspecial() {
        return solicitudEspecial;
    }

    public int getNumeroNoches() {
        return (int) ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
    }

    @Override
    public String toString() {
        return "Reserva " + id + " - " + cliente.getNombre() + " - " + habitacion.getCodigo()
                + " (" + fechaEntrada + " a " + fechaSalida + ", " + getNumeroNoches() + " noches)";
    }
}
