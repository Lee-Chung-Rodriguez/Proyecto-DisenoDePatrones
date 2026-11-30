package hotel.factory;

import hotel.comun.Habitacion;

/** Factory Method (Creator): cada subclase decide qué habitación crear. */
public abstract class HabitacionFactory {

    public abstract Habitacion crearHabitacion(String codigo, int piso);

    /** Crea la habitación de este tipo con los datos guardados en MySQL (capacidad, tarifa y estado propios). */
    public abstract Habitacion reconstruirHabitacion(String codigo, int piso, int capacidad, double precioBase, String estado);

    /** Normaliza el código y delega la creación en crearHabitacion(). */
    public Habitacion registrarHabitacion(String codigo, int piso) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la habitación es obligatorio.");
        }
        return crearHabitacion(codigo.trim().toUpperCase(), piso);
    }
}
