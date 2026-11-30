package hotel.comun;

import java.util.Locale;

/** Fila de la tabla pagos: un intento de cobro aprobado o rechazado. */
public class PagoRegistrado {

    private final long id;
    private final String idReserva;
    private final double monto;
    private final String medio;
    private final String estado;
    private final String codigoOperacion;
    private final String mensaje;
    private final String usuario;
    private final String fecha;

    public PagoRegistrado(long id, String idReserva, double monto, String medio, String estado,
                          String codigoOperacion, String mensaje, String usuario, String fecha) {
        this.id = id;
        this.idReserva = idReserva;
        this.monto = monto;
        this.medio = medio;
        this.estado = estado;
        this.codigoOperacion = codigoOperacion;
        this.mensaje = mensaje;
        this.usuario = usuario;
        this.fecha = fecha;
    }

    public long getId() {
        return id;
    }

    public String getIdReserva() {
        return idReserva;
    }

    public double getMonto() {
        return monto;
    }

    public String getMedio() {
        return medio;
    }

    public String getEstado() {
        return estado;
    }

    public String getCodigoOperacion() {
        return codigoOperacion;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "#%d | %s | %s | S/ %.2f | %s | %s | %s | por %s",
                id, fecha, idReserva, monto, medio, estado, mensaje, usuario);
    }
}
