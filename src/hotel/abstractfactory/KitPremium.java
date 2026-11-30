package hotel.abstractfactory;

import java.util.List;

/** Amenidades de categoría alta. */
public class KitPremium implements KitAmenidades {

    @Override
    public List<String> getContenido() {
        return List.of("Jabón de lujo", "Shampoo", "Toallas", "Bata", "Zapatillas", "Cafetera");
    }

    @Override
    public String toString() {
        return "Kit premium";
    }
}
