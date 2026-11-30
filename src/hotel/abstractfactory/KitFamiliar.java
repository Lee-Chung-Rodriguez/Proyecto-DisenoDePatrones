package hotel.abstractfactory;

import java.util.List;

/** Amenidades para familias con niños. */
public class KitFamiliar implements KitAmenidades {

    @Override
    public List<String> getContenido() {
        return List.of("Jabón", "Shampoo", "Toallas", "Kit infantil", "Juegos de mesa");
    }

    @Override
    public String toString() {
        return "Kit familiar";
    }
}
