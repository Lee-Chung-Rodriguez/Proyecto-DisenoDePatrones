package hotel.abstractfactory;

import hotel.comun.Habitacion;
import hotel.comun.HabitacionSimple;

/** Familia económica: habitación simple, kit básico, política no reembolsable. */
public class CategoriaEconomicaFactory implements CategoriaHospedajeFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new HabitacionSimple(codigo, piso);
    }

    @Override
    public KitAmenidades crearKitAmenidades() {
        return new KitBasico();
    }

    @Override
    public PoliticaCancelacion crearPoliticaCancelacion() {
        return new PoliticaNoReembolsable();
    }
}
