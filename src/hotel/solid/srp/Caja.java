package hotel.solid.srp;

import hotel.comun.Factura;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.repositorio.PagoRepositorio;
import hotel.singleton.ConfiguracionHotel;
import hotel.solid.isp.Facturacion;

/** SRP: gestiona importes, cobros rechazados y consulta de facturas; el IGV se toma de ConfiguracionHotel. */
public class Caja implements Facturacion {

    private final PagoRepositorio pagos;

    public Caja(PagoRepositorio pagos) {
        if (pagos == null) {
            throw new IllegalArgumentException("El repositorio de pagos es obligatorio.");
        }
        this.pagos = pagos;
    }

    /** Subtotal + IGV de la configuración vigente, redondeados a céntimos. */
    public Liquidacion liquidar(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("El subtotal no puede ser negativo.");
        }
        double igv = redondear(subtotal * ConfiguracionHotel.getInstancia().getTasaIGV());
        return new Liquidacion(redondear(subtotal), igv, redondear(subtotal + igv));
    }

    public double calcularTotalConIGV(double subtotal) {
        return liquidar(subtotal).getTotal();
    }

    /** Deja constancia en MySQL de un cobro rechazado; el huésped sigue alojado. */
    public void registrarCobroRechazado(Reserva r, double monto, String medio, ResultadoPago resultado) {
        pagos.registrar(r.getId(), monto, medio, resultado);
    }

    @Override
    public Factura consultarFactura(Reserva r) {
        return pagos.buscarFactura(r.getId());
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
