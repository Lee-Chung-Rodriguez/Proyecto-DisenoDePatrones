package hotel.solid.dip;

import hotel.comun.Reserva;
import java.util.HashMap;
import java.util.Map;

/** Repositorio simulado en memoria (no usa driver de MongoDB); sirve para ejecutar sin base de datos. */
public class ReservaRepositoryMongo implements ReservaRepository {

    private final Map<String, Reserva> documentos = new HashMap<>();

    @Override
    public void guardar(Reserva r) {
        documentos.put(r.getId(), r);
    }

    @Override
    public Reserva buscar(String id) {
        return documentos.get(id);
    }
}
