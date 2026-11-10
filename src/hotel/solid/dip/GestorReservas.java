package hotel.solid.dip;

import hotel.comun.Reserva;

/**
 * DIP: GestorReservas depende de la abstracción ReservaRepository,
 * no de MySQL ni de Mongo; la implementación se inyecta por constructor.
 */
public class GestorReservas {

    private final ReservaRepository repo;

    public GestorReservas(ReservaRepository repo) {
        if (repo == null) {
            throw new IllegalArgumentException("El repositorio es obligatorio.");
        }
        this.repo = repo;
    }

    public void crearReserva(Reserva r) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        if (repo.buscar(r.getId()) != null) {
            throw new IllegalStateException("Ya existe una reserva con el id " + r.getId() + ".");
        }
        repo.guardar(r);
    }

    /** @return la reserva, o null si no existe. */
    public Reserva consultarReserva(String id) {
        return repo.buscar(id);
    }
}
