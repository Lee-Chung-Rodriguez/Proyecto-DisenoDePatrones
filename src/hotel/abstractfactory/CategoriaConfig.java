package hotel.abstractfactory;

/** Datos de una categoría guardada en MySQL: tipo de habitación, kit de amenidades y política de cancelación. */
public class CategoriaConfig {

    public static final String[] KITS = {"BASICO", "FAMILIAR", "PREMIUM"};
    public static final String[] POLITICAS = {"NO_REEMBOLSABLE", "PARCIAL", "FLEXIBLE"};

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final String tipoHabitacion;
    private final String kit;
    private final String politica;

    public CategoriaConfig(int id, String nombre, String descripcion, String tipoHabitacion, String kit, String politica) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion == null ? "" : descripcion;
        this.tipoHabitacion = tipoHabitacion;
        this.kit = kit;
        this.politica = politica;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getTipoHabitacion() {
        return tipoHabitacion;
    }

    public String getKit() {
        return kit;
    }

    public String getPolitica() {
        return politica;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
