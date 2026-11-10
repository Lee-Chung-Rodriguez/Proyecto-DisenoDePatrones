package hotel.solid.srp;

import hotel.comun.Reserva;
import hotel.singleton.ConfiguracionHotel;
import hotel.solid.isp.Facturacion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * SRP: Caja solo gestiona la facturación.
 * Consulta el IGV a la única instancia de ConfiguracionHotel (Singleton).
 */
public class Caja implements Facturacion {

    private final List<String> facturas = new ArrayList<>();

    /** Factura la estadía al precio base de la habitación. */
    @Override
    public void generarFactura(Reserva r) {
        generarFactura(r, r.getHabitacion().getPrecioBase() * r.getNumeroNoches());
    }

    /** Factura la estadía sobre un subtotal ya calculado (por ejemplo, con una ReglaPrecio). */
    public void generarFactura(Reserva r, double subtotal) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        if (subtotal < 0) {
            throw new IllegalArgumentException("El subtotal no puede ser negativo.");
        }
        ConfiguracionHotel cfg = ConfiguracionHotel.getInstancia();
        double igv = redondear(subtotal * cfg.getTasaIGV());
        double total = redondear(subtotal + igv);
        String numero = String.format("F001-%04d", facturas.size() + 1);
        facturas.add(String.format(Locale.US,
                "%s | %s | Reserva %s | Cliente: %s | %d noches | Subtotal %s %.2f | IGV %.2f | Total %s %.2f",
                numero, cfg.getNombreHotel(), r.getId(), r.getCliente().getNombre(),
                r.getNumeroNoches(), cfg.getMoneda(), redondear(subtotal), igv, cfg.getMoneda(), total));
    }

    public double calcularTotalConIGV(double subtotal) {
        double igv = subtotal * ConfiguracionHotel.getInstancia().getTasaIGV();
        return redondear(subtotal + igv);
    }

    public List<String> getFacturas() {
        return Collections.unmodifiableList(facturas);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
