package hotel.abstractfactory;

import hotel.comun.Habitacion;

/** Resultado armado: habitación, kit y política de una misma categoría. */
public class Alojamiento {

    private final Habitacion habitacion;
    private final KitAmenidades kit;
    private final PoliticaCancelacion politica;

    public Alojamiento(Habitacion habitacion, KitAmenidades kit, PoliticaCancelacion politica) {
        if (habitacion == null || kit == null || politica == null) {
            throw new IllegalArgumentException("El alojamiento requiere habitación, kit y política.");
        }
        this.habitacion = habitacion;
        this.kit = kit;
        this.politica = politica;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public KitAmenidades getKit() {
        return kit;
    }

    public PoliticaCancelacion getPolitica() {
        return politica;
    }

    @Override
    public String toString() {
        return habitacion + " | " + kit + " " + kit.getContenido() + " | " + politica;
    }
}
