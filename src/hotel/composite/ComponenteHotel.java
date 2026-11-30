package hotel.composite;

/** Composite (Component): trata igual a una habitación y a un grupo de ellas. */
public interface ComponenteHotel {

    String getNombre();

    int contarHabitaciones();

    int calcularCapacidad();

    /** Ingreso por noche si todas las habitaciones se ocuparan a precio base. */
    double calcularIngresoPotencial();

    /** Imprime la estructura en consola con sangría por nivel. */
    void mostrarEstructura(int nivel);

    /** Igual que mostrarEstructura pero devuelve el texto, para mostrarlo en la vista. */
    String describirEstructura(int nivel);
}
