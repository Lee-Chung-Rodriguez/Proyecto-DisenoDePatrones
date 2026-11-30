package hotel.comun;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Reserva inmutable; valida fechas y capacidad al construirse. */
public class Reserva {

    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_EN_CURSO = "EN_CURSO";
    public static final String ESTADO_FINALIZADA = "FINALIZADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";

    private final String id;
    private final Cliente cliente;
    private final Habitacion habitacion;
    private final LocalDate fechaEntrada;
    private final LocalDate fechaSalida;
    private final int numeroHuespedes;
    private final String solicitudEspecial;
    private final String estado;

    public Reserva(String id, Cliente cliente, Habitacion habitacion,
                   LocalDate fechaEntrada, LocalDate fechaSalida,
                   int numeroHuespedes, String solicitudEspecial) {
        this(id, cliente, habitacion, fechaEntrada, fechaSalida, numeroHuespedes, solicitudEspecial, ESTADO_CONFIRMADA);
    }

    /** Reserva con estado explícito (la que se lee de MySQL). */
    public Reserva(String id, Cliente cliente, Habitacion habitacion,
                   LocalDate fechaEntrada, LocalDate fechaSalida,
                   int numeroHuespedes, String solicitudEspecial, String estado) {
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
        this.estado = estado == null || estado.isBlank() ? ESTADO_CONFIRMADA : estado;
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

    public String getEstado() {
        return estado;
    }

    /** Copia de la reserva con el id que asignó MySQL (el Builder entrega un id provisional). */
    public Reserva conId(String nuevoId) {
        return new Reserva(nuevoId, cliente, habitacion, fechaEntrada, fechaSalida,
                numeroHuespedes, solicitudEspecial, estado);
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
