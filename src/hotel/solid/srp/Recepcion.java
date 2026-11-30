package hotel.solid.srp;

import hotel.comun.Factura;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.solid.dip.ReservaRepository;
import hotel.solid.isp.CheckIn;
import hotel.solid.isp.CheckOut;

/** SRP: gestiona la estadía (ingreso y salida de huéspedes); el estado vive en MySQL, no en memoria. */
public class Recepcion implements CheckIn, CheckOut {

    private final ReservaRepository repositorio;

    public Recepcion(ReservaRepository repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("El repositorio es obligatorio.");
        }
        this.repositorio = repositorio;
    }

    @Override
    public void registrarEntrada(Reserva r) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        repositorio.registrarEntrada(r.getId());
    }

    @Override
    public Factura registrarSalida(Reserva r, ResultadoPago pago, String medio, Liquidacion liquidacion) {
        if (r == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        return repositorio.registrarSalida(r.getId(), pago, medio, liquidacion);
    }

    /** Consulta el estado vigente en MySQL: el huésped está alojado cuando su reserva está EN_CURSO. */
    public boolean estaAlojado(Reserva r) {
        if (r == null) {
            return false;
        }
        Reserva actual = repositorio.buscar(r.getId());
        return actual != null && Reserva.ESTADO_EN_CURSO.equals(actual.getEstado());
    }
}
