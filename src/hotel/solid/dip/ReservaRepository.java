package hotel.solid.dip;

import hotel.comun.Reserva;

/** DIP: abstracción de persistencia de reservas; buscar() devuelve null si no existe. */
public interface ReservaRepository {

    void guardar(Reserva r);

    Reserva buscar(String id);
}
