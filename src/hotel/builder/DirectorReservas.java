package hotel.builder;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import java.time.LocalDate;

/** Director: define las recetas de construcción (reserva rápida y completa) sobre el builder que se le asigne. */
public class DirectorReservas {

    private ReservaBuilder builder;

    public DirectorReservas(ReservaBuilder builder) {
        this.builder = validar(builder);
    }

    /** Permite cambiar de builder (individual o corporativo) según el cliente. */
    public void setBuilder(ReservaBuilder builder) {
        this.builder = validar(builder);
    }

    private static ReservaBuilder validar(ReservaBuilder builder) {
        if (builder == null) {
            throw new IllegalArgumentException("El builder es obligatorio.");
        }
        return builder;
    }

    /** Un huésped, sin solicitud especial; la salida se calcula con las noches. */
    public Reserva reservaRapida(Cliente c, Habitacion h, LocalDate entrada, int noches) {
        if (noches < 1) {
            throw new IllegalArgumentException("La reserva debe tener al menos 1 noche.");
        }
        return builder.conCliente(c)
                .conHabitacion(h)
                .conFechas(entrada, entrada.plusDays(noches))
                .construir();
    }

    public Reserva reservaCompleta(Cliente c, Habitacion h, LocalDate entrada, LocalDate salida,
                                   int huespedes, String solicitud) {
        return builder.conCliente(c)
                .conHabitacion(h)
                .conFechas(entrada, salida)
                .conHuespedes(huespedes)
                .conSolicitudEspecial(solicitud)
                .construir();
    }
}
