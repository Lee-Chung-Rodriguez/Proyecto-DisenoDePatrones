package hotel.factory;

import hotel.comun.Habitacion;
import hotel.comun.HabitacionFamiliar;

/** Factory Method: crea habitaciones familiares. */
public class HabitacionFamiliarFactory extends HabitacionFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new HabitacionFamiliar(codigo, piso);
    }

    @Override
    public Habitacion reconstruirHabitacion(String codigo, int piso, int capacidad, double precioBase, String estado) {
        return new HabitacionFamiliar(codigo, piso, capacidad, precioBase, estado);
    }
}
