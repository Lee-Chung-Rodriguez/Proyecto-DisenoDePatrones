package hotel.abstractfactory;

import hotel.comun.Habitacion;

/** Abstract Factory: crea la familia completa de una categoría (habitación, kit y política). */
public interface CategoriaHospedajeFactory {

    Habitacion crearHabitacion(String codigo, int piso);

    KitAmenidades crearKitAmenidades();

    PoliticaCancelacion crearPoliticaCancelacion();
}
