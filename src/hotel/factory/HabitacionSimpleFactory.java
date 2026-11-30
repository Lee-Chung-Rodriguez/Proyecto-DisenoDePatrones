package hotel.factory;

import hotel.comun.Habitacion;
import hotel.comun.HabitacionSimple;

/** Factory Method: crea habitaciones simples. */
public class HabitacionSimpleFactory extends HabitacionFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new HabitacionSimple(codigo, piso);
    }

    @Override
    public Habitacion reconstruirHabitacion(String codigo, int piso, int capacidad, double precioBase, String estado) {
        return new HabitacionSimple(codigo, piso, capacidad, precioBase, estado);
    }
}
