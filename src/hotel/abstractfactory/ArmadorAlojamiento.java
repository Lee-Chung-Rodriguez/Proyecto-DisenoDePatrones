package hotel.abstractfactory;

/** Cliente de la fábrica: arma un Alojamiento usando solo la interfaz CategoriaHospedajeFactory. */
public class ArmadorAlojamiento {

    private final CategoriaHospedajeFactory fabrica;

    public ArmadorAlojamiento(CategoriaHospedajeFactory fabrica) {
        if (fabrica == null) {
            throw new IllegalArgumentException("La fábrica de categoría es obligatoria.");
        }
        this.fabrica = fabrica;
    }

    public Alojamiento armar(String codigo, int piso) {
        return new Alojamiento(
                fabrica.crearHabitacion(codigo, piso),
                fabrica.crearKitAmenidades(),
                fabrica.crearPoliticaCancelacion());
    }
}
