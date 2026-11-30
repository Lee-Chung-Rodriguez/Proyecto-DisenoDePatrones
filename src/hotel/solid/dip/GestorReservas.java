package hotel.solid.dip;

import hotel.comun.Reserva;
import java.util.List;

/** DIP: crea, consulta, modifica y cancela reservas a través de ReservaRepository (se inyecta por constructor). */
public class GestorReservas {

    private final ReservaRepository repo;

    public GestorReservas(ReservaRepository repo) {
        if (repo == null) {
            throw new IllegalArgumentException("El repositorio es obligatorio.");
        }
        this.repo = repo;
    }

    /** @return la reserva guardada, con el id definitivo asignado por MySQL. */
    public Reserva crearReserva(Reserva r) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        return repo.guardar(r);
    }

    public Reserva consultarReserva(String id) {
        return repo.buscar(id);
    }

    public List<Reserva> listarReservas() {
        return repo.listar();
    }

    public void modificarReserva(Reserva r) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        repo.modificar(r);
    }

    public void cancelarReserva(String id) {
        repo.cancelar(id);
    }
}
