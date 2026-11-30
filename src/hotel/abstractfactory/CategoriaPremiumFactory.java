package hotel.abstractfactory;

import hotel.comun.Habitacion;
import hotel.comun.Suite;

/** Familia premium: suite, kit premium, política flexible. */
public class CategoriaPremiumFactory implements CategoriaHospedajeFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new Suite(codigo, piso);
    }

    @Override
    public KitAmenidades crearKitAmenidades() {
        return new KitPremium();
    }

    @Override
    public PoliticaCancelacion crearPoliticaCancelacion() {
        return new PoliticaFlexible();
    }
}
