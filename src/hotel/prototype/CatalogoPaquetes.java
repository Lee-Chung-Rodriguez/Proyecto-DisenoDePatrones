package hotel.prototype;

import hotel.repositorio.PaqueteRepositorio;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Prototype (registro): guarda plantillas de paquetes y entrega siempre un clon nuevo por clave.
 * Las plantillas se leen de MySQL (recargar) y cada alta o cambio se guarda en MySQL antes de
 * actualizar el registro; el mapa es solo la copia de trabajo del patrón.
 */
public final class CatalogoPaquetes {

    private final PaqueteRepositorio repositorio;
    private final Map<String, PaqueteEstadia> plantillas = new HashMap<>();

    public CatalogoPaquetes(PaqueteRepositorio repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("El repositorio de paquetes es obligatorio.");
        }
        this.repositorio = repositorio;
    }

    /** Vuelve a leer todas las plantillas desde MySQL. */
    public void recargar() {
        Map<String, PaqueteEstadia> cargadas = repositorio.cargar();
        plantillas.clear();
        plantillas.putAll(cargadas);
    }

    /** Guarda una copia en MySQL y en el registro, para que la plantilla no cambie si se modifica el original. */
    public void registrar(String clave, PaqueteEstadia p) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del paquete es obligatoria.");
        }
        if (p == null) {
            throw new IllegalArgumentException("El paquete es obligatorio.");
        }
        PaqueteEstadia copia = p.clonar();
        repositorio.guardar(clave, copia);
        plantillas.put(clave, copia);
    }

    public void eliminar(String clave) {
        repositorio.eliminar(clave);
        plantillas.remove(clave);
    }

    public PaqueteEstadia obtenerClon(String clave) {
        PaqueteEstadia plantilla = plantillas.get(clave);
        if (plantilla == null) {
            throw new IllegalArgumentException("No existe un paquete con la clave " + clave + ".");
        }
        return plantilla.clonar();
    }

    public List<String> getClaves() {
        return new ArrayList<>(plantillas.keySet());
    }
}
