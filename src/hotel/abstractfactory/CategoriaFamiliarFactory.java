package hotel.abstractfactory;

import hotel.comun.Habitacion;
import hotel.comun.HabitacionFamiliar;

/** Familia familiar: habitación familiar, kit familiar, política parcial. */
public class CategoriaFamiliarFactory implements CategoriaHospedajeFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new HabitacionFamiliar(codigo, piso);
    }

    @Override
    public KitAmenidades crearKitAmenidades() {
        return new KitFamiliar();
    }

    @Override
    public PoliticaCancelacion crearPoliticaCancelacion() {
        return new PoliticaParcial();
    }
}
