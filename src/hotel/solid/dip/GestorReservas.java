package hotel.solid.dip;

import hotel.comun.Reserva;

/** DIP: crea y consulta reservas a través de ReservaRepository (se inyecta por constructor). */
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

    public Reserva consultarReserva(String id) {
        return repo.buscar(id);
    }
}
