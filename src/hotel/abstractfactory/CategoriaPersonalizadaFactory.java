package hotel.abstractfactory;

import hotel.comun.Habitacion;
import hotel.factory.HabitacionFamiliarFactory;
import hotel.factory.HabitacionFactory;
import hotel.factory.HabitacionSimpleFactory;
import hotel.factory.SuiteFactory;

/** Familia armada a partir de una fila de la tabla categorias cuando no coincide con las tres familias estándar. */
public class CategoriaPersonalizadaFactory implements CategoriaHospedajeFactory {

    private final CategoriaConfig config;

    public CategoriaPersonalizadaFactory(CategoriaConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        this.config = config;
    }

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        HabitacionFactory f;
        switch (config.getTipoHabitacion()) {
            case "Suite":
                f = new SuiteFactory();
                break;
            case "Familiar":
                f = new HabitacionFamiliarFactory();
                break;
            default:
                f = new HabitacionSimpleFactory();
        }
        return f.crearHabitacion(codigo, piso);
    }

    @Override
    public KitAmenidades crearKitAmenidades() {
        switch (config.getKit()) {
            case "PREMIUM":
                return new KitPremium();
            case "FAMILIAR":
                return new KitFamiliar();
            default:
                return new KitBasico();
        }
    }

    @Override
    public PoliticaCancelacion crearPoliticaCancelacion() {
        switch (config.getPolitica()) {
            case "FLEXIBLE":
                return new PoliticaFlexible();
            case "PARCIAL":
                return new PoliticaParcial();
            default:
                return new PoliticaNoReembolsable();
        }
    }
}
