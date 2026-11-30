package hotel.builder;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import java.time.LocalDate;

/** Builder: arma una Reserva paso a paso; construir() valida y entrega la reserva. */
public interface ReservaBuilder {

    ReservaBuilder conCliente(Cliente c);

    ReservaBuilder conHabitacion(Habitacion h);

    ReservaBuilder conFechas(LocalDate entrada, LocalDate salida);

    ReservaBuilder conHuespedes(int n);

    ReservaBuilder conSolicitudEspecial(String texto);

    Reserva construir();
}
