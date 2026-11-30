package hotel.abstractfactory;

/** Elige la fábrica concreta de una categoría: las tres familias estándar o una personalizada. */
public final class FabricaCategorias {

    private FabricaCategorias() {
    }

    public static CategoriaHospedajeFactory para(CategoriaConfig c) {
        if ("Simple".equals(c.getTipoHabitacion()) && "BASICO".equals(c.getKit()) && "NO_REEMBOLSABLE".equals(c.getPolitica())) {
            return new CategoriaEconomicaFactory();
        }
        if ("Familiar".equals(c.getTipoHabitacion()) && "FAMILIAR".equals(c.getKit()) && "PARCIAL".equals(c.getPolitica())) {
            return new CategoriaFamiliarFactory();
        }
        if ("Suite".equals(c.getTipoHabitacion()) && "PREMIUM".equals(c.getKit()) && "FLEXIBLE".equals(c.getPolitica())) {
            return new CategoriaPremiumFactory();
        }
        return new CategoriaPersonalizadaFactory(c);
    }
}
