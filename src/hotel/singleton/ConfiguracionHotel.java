package hotel.singleton;

import hotel.repositorio.ConfiguracionRepositorio;
import hotel.seguridad.Usuario;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Singleton: única configuración del hotel (nombre, moneda, IGV, horas de check-in/out), guardada en la tabla
 * configuracion de MySQL. Se obtiene con getInstancia(); actualizar() persiste los cambios y refresca la instancia.
 */
public class ConfiguracionHotel {

    private static ConfiguracionHotel instancia;

    private final ConfiguracionRepositorio repositorio = new ConfiguracionRepositorio();
    private String nombreHotel;
    private String moneda;
    private double tasaIGV;
    private LocalTime horaCheckIn;
    private LocalTime horaCheckOut;

    private ConfiguracionHotel() {
        recargar();
    }

    public static synchronized ConfiguracionHotel getInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionHotel();
        }
        return instancia;
    }

    /** Vuelve a leer los valores desde MySQL. */
    public synchronized void recargar() {
        Map<String, String> v = repositorio.leer();
        try {
            nombreHotel = requerido(v, "nombre_hotel");
            moneda = requerido(v, "moneda");
            tasaIGV = Double.parseDouble(requerido(v, "tasa_igv"));
            horaCheckIn = LocalTime.parse(requerido(v, "hora_checkin"));
            horaCheckOut = LocalTime.parse(requerido(v, "hora_checkout"));
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new hotel.database.ErrorPersistencia("La tabla configuracion tiene un valor inválido: " + e.getMessage(), e);
        }
    }

    /** Valida, guarda en MySQL (requiere CONFIG_EDITAR) y refresca la instancia. */
    public synchronized void actualizar(Usuario usuario, String nombre, String moneda, double tasaIGV,
                                        String horaCheckIn, String horaCheckOut) {
        if (nombre == null || nombre.isBlank() || moneda == null || moneda.isBlank()) {
            throw new IllegalArgumentException("El nombre del hotel y la moneda son obligatorios.");
        }
        if (tasaIGV < 0 || tasaIGV > 1) {
            throw new IllegalArgumentException("El IGV debe estar entre 0 y 100 %.");
        }
        try {
            LocalTime.parse(horaCheckIn.trim());
            LocalTime.parse(horaCheckOut.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Las horas deben tener el formato HH:mm (por ejemplo 14:00).");
        }
        Map<String, String> valores = new LinkedHashMap<>();
        valores.put("nombre_hotel", nombre.trim());
        valores.put("moneda", moneda.trim().toUpperCase());
        valores.put("tasa_igv", String.valueOf(tasaIGV));
        valores.put("hora_checkin", horaCheckIn.trim());
        valores.put("hora_checkout", horaCheckOut.trim());
        repositorio.guardar(usuario, valores);
        recargar();
    }

    private static String requerido(Map<String, String> v, String clave) {
        String valor = v.get(clave);
        if (valor == null) {
            throw new hotel.database.ErrorPersistencia("Falta '" + clave + "' en la tabla configuracion.");
        }
        return valor;
    }

    public synchronized String getNombreHotel() {
        return nombreHotel;
    }

    public synchronized String getMoneda() {
        return moneda;
    }

    public synchronized double getTasaIGV() {
        return tasaIGV;
    }

    public synchronized LocalTime getHoraCheckIn() {
        return horaCheckIn;
    }

    public synchronized LocalTime getHoraCheckOut() {
        return horaCheckOut;
    }
}
