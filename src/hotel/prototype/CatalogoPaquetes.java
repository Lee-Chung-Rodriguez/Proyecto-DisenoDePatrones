package hotel.prototype;

import hotel.comun.HabitacionFamiliar;
import hotel.comun.HabitacionSimple;
import hotel.comun.Suite;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Prototype (registro): guarda plantillas de paquetes y entrega siempre un clon nuevo por clave. */
public final class CatalogoPaquetes {

    public static final String LUNA_DE_MIEL = "LUNA_DE_MIEL";
    public static final String CORPORATIVO = "CORPORATIVO";
    public static final String FAMILIAR = "FAMILIAR";

    private final Map<String, PaqueteEstadia> plantillas = new HashMap<>();

    public CatalogoPaquetes() {
        PaqueteEstadia lunaDeMiel = new PaqueteEstadia("Luna de miel", Suite.TIPO, 3, 0.10);
        lunaDeMiel.agregarServicio("Desayuno");
        lunaDeMiel.agregarServicio("Spa");
        registrar(LUNA_DE_MIEL, lunaDeMiel);

        PaqueteEstadia corporativo = new PaqueteEstadia("Corporativo", HabitacionSimple.TIPO, 2, 0.15);
        corporativo.agregarServicio("Desayuno");
        corporativo.agregarServicio("Estacionamiento");
        registrar(CORPORATIVO, corporativo);

        PaqueteEstadia familiar = new PaqueteEstadia("Familiar", HabitacionFamiliar.TIPO, 4, 0.05);
        familiar.agregarServicio("Desayuno");
        familiar.agregarServicio("Lavandería");
        registrar(FAMILIAR, familiar);
    }

    /** Guarda una copia, para que la plantilla no cambie si se modifica el original. */
    public void registrar(String clave, PaqueteEstadia p) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del paquete es obligatoria.");
        }
        if (p == null) {
            throw new IllegalArgumentException("El paquete es obligatorio.");
        }
        plantillas.put(clave, p.clonar());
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
