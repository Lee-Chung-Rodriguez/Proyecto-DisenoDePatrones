package hotel.solid.dip;

import hotel.comun.Factura;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import java.util.List;

/** DIP: abstracción de persistencia de reservas; la única implementación usa MySQL. */
public interface ReservaRepository {

    /** Registra la reserva y devuelve la copia con el id que asignó la base de datos. */
    Reserva guardar(Reserva r);

    /** @return la reserva o null si no existe. */
    Reserva buscar(String id);

    List<Reserva> listar();

    /** Cambia habitación, fechas, huéspedes y solicitud de una reserva CONFIRMADA. */
    void modificar(Reserva r);

    void cancelar(String id);

    /** Check-in: reserva EN_CURSO y habitación OCUPADA. */
    void registrarEntrada(String id);

    /** Check-out atómico: pago aprobado, reserva FINALIZADA, habitación LIBRE y factura. */
    Factura registrarSalida(String id, ResultadoPago pago, String medio, Liquidacion liquidacion);
}
