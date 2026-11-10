package hotel.singleton;

import java.time.LocalTime;

/**
 * PATRÓN SINGLETON.
 *
 * ¿Qué problema tengo?
 * Caja y Recepción creaban su propia configuración y el IGV o las horas de
 * check-in/out podían diferir entre módulos.
 *
 * ¿Por qué este patrón lo resuelve?
 * Garantiza una sola instancia con un único punto de acceso global.
 *
 * ¿Cómo lo implementé?
 * Constructor privado, atributo estático y getInstancia() sincronizado.
 */
public class ConfiguracionHotel {

    private static ConfiguracionHotel instancia;

    private final String nombreHotel;
    private final String moneda;
    private final double tasaIGV;
    private final LocalTime horaCheckIn;
    private final LocalTime horaCheckOut;

    private ConfiguracionHotel() {
        this.nombreHotel = "Hotel Plaza Real";
        this.moneda = "PEN";
        this.tasaIGV = 0.18;
        this.horaCheckIn = LocalTime.of(14, 0);
        this.horaCheckOut = LocalTime.of(12, 0);
    }

    public static synchronized ConfiguracionHotel getInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionHotel();
        }
        return instancia;
    }

    public String getNombreHotel() {
        return nombreHotel;
    }

    public String getMoneda() {
        return moneda;
    }

    public double getTasaIGV() {
        return tasaIGV;
    }

    public LocalTime getHoraCheckIn() {
        return horaCheckIn;
    }

    public LocalTime getHoraCheckOut() {
        return horaCheckOut;
    }
}
