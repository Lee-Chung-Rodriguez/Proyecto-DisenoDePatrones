package hotel.factory;

import hotel.comun.Habitacion;
import hotel.comun.Suite;

/** Factory Method: crea suites. */
public class SuiteFactory extends HabitacionFactory {

    @Override
    public Habitacion crearHabitacion(String codigo, int piso) {
        return new Suite(codigo, piso);
    }

    @Override
    public Habitacion reconstruirHabitacion(String codigo, int piso, int capacidad, double precioBase, String estado) {
        return new Suite(codigo, piso, capacidad, precioBase, estado);
    }
}
