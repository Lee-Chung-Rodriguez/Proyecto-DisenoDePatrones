package hotel.solid.dip;

import hotel.comun.Reserva;
import java.util.HashMap;
import java.util.Map;

/**
 * Segunda implementación de ReservaRepository (la del UML para "Mongo").
 * Está SIMULADA en memoria: no usa ningún driver de MongoDB. Sirve para
 * demostrar el DIP y para ejecutar la aplicación sin base de datos.
 */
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
