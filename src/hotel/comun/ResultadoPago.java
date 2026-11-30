package hotel.comun;

/** Resultado uniforme de un cobro, sin importar el proveedor de pago. */
public class ResultadoPago {

    private final boolean aprobado;
    private final String codigoOperacion;
    private final String mensaje;

    public ResultadoPago(boolean aprobado, String codigoOperacion, String mensaje) {
        this.aprobado = aprobado;
        this.codigoOperacion = codigoOperacion == null ? "" : codigoOperacion;
        this.mensaje = mensaje == null ? "" : mensaje;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public String getCodigoOperacion() {
        return codigoOperacion;
    }

    public String getMensaje() {
        return mensaje;
    }

    @Override
    public String toString() {
        return (aprobado ? "APROBADO" : "RECHAZADO") + " [" + codigoOperacion + "] " + mensaje;
    }
}
