package hotel.solid.dip;

import hotel.comun.Reserva;

/** DIP: abstracción de la que depende GestorReservas; no conoce SQL ni Mongo. */
public interface ReservaRepository {

    void guardar(Reserva r);

    /** @return la reserva, o null si no existe. */
    Reserva buscar(String id);
}
