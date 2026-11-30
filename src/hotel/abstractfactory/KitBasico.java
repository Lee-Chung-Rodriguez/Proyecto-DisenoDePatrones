package hotel.abstractfactory;

import java.util.List;

/** Amenidades esenciales. */
public class KitBasico implements KitAmenidades {

    @Override
    public List<String> getContenido() {
        return List.of("Jabón", "Shampoo", "Toallas");
    }

    @Override
    public String toString() {
        return "Kit básico";
    }
}
