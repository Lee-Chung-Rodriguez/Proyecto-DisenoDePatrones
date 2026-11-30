package hotel.facade;

import hotel.adapter.ServicioCobros;
import hotel.builder.DirectorReservas;
import hotel.builder.ReservaBuilder;
import hotel.builder.ReservaBuilderCorporativo;
import hotel.builder.ReservaBuilderIndividual;
import hotel.comun.Cliente;
import hotel.comun.Factura;
import hotel.comun.Habitacion;
import hotel.comun.Liquidacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.repositorio.ServicioRepositorio;
import hotel.solid.dip.GestorReservas;
import hotel.solid.ocp.CalculadoraTarifa;
import hotel.solid.srp.Caja;
import hotel.solid.srp.Recepcion;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Facade: interfaz única para reservar, hacer check-in y check-out; coordina los subsistemas internos. */
public class HotelFacade {

    private final GestorReservas gestorReservas;
    private final Recepcion recepcion;
    private final Caja caja;
    private final CalculadoraTarifa calculadoraTarifa;
    private final ServicioCobros servicioCobros;
    private final DirectorReservas directorReservas;
    private final ServicioRepositorio servicios;
    private final ReservaBuilder builderIndividual = new ReservaBuilderIndividual();
    private final ReservaBuilder builderCorporativo = new ReservaBuilderCorporativo();

    public HotelFacade(GestorReservas gestorReservas, Recepcion recepcion, Caja caja,
                       CalculadoraTarifa calculadoraTarifa, ServicioCobros servicioCobros,
                       DirectorReservas directorReservas, ServicioRepositorio servicios) {
        if (gestorReservas == null || recepcion == null || caja == null || calculadoraTarifa == null
                || servicioCobros == null || directorReservas == null || servicios == null) {
            throw new IllegalArgumentException("La fachada requiere todos sus subsistemas.");
        }
        this.gestorReservas = gestorReservas;
        this.recepcion = recepcion;
        this.caja = caja;
        this.calculadoraTarifa = calculadoraTarifa;
        this.servicioCobros = servicioCobros;
        this.directorReservas = directorReservas;
        this.servicios = servicios;
    }

    /** Reserva rápida: un huésped y sin solicitud especial. */
    public Reserva reservarHabitacion(Cliente c, Habitacion h, LocalDate entrada, LocalDate salida) {
        validarFechas(entrada, salida);
        directorReservas.setBuilder(builderPara(c));
        int noches = (int) ChronoUnit.DAYS.between(entrada, salida);
        Reserva r = directorReservas.reservaRapida(c, h, entrada, noches);
        return gestorReservas.crearReserva(r);
    }

    /** Reserva completa con número de huéspedes y solicitud especial. */
    public Reserva reservarHabitacion(Cliente c, Habitacion h, LocalDate entrada, LocalDate salida,
                                      int huespedes, String solicitud) {
        validarFechas(entrada, salida);
        directorReservas.setBuilder(builderPara(c));
        Reserva r = directorReservas.reservaCompleta(c, h, entrada, salida, huespedes, solicitud);
        return gestorReservas.crearReserva(r);
    }

    public Reserva consultarReserva(String idReserva) {
        return gestorReservas.consultarReserva(idReserva);
    }

    public List<Reserva> listarReservas() {
        return gestorReservas.listarReservas();
    }

    /** Modifica una reserva CONFIRMADA; el cliente y la habitación deben existir en MySQL. */
    public Reserva modificarReserva(String idReserva, Cliente c, Habitacion h, LocalDate entrada,
                                    LocalDate salida, int huespedes, String solicitud) {
        validarFechas(entrada, salida);
        builderPara(c);
        Reserva actualizada = new Reserva(idReserva, c, h, entrada, salida, huespedes, solicitud);
        gestorReservas.modificarReserva(actualizada);
        return actualizada;
    }

    public void cancelarReserva(String idReserva) {
        gestorReservas.cancelarReserva(idReserva);
    }

    public void realizarCheckIn(String idReserva) {
        recepcion.registrarEntrada(obtener(idReserva));
    }

    /**
     * Cobra la estadía (tarifa activa por noches + servicios contratados + IGV). Si el pago se aprueba, MySQL
     * registra en una sola transacción el pago, la salida, la habitación libre y la factura; si se rechaza,
     * queda registrado el intento y el huésped continúa alojado.
     */
    public ResultadoPago realizarCheckOut(String idReserva) {
        Reserva r = obtener(idReserva);
        if (!recepcion.estaAlojado(r)) {
            throw new IllegalStateException(r.getCliente().getNombre() + " no tiene una entrada registrada.");
        }
        Liquidacion liquidacion = caja.liquidar(calcularSubtotal(r));
        String medio = servicioCobros.getMedio();
        ResultadoPago resultado = servicioCobros.cobrarReserva(r, liquidacion.getTotal());
        if (resultado.isAprobado()) {
            recepcion.registrarSalida(r, resultado, medio, liquidacion);
        } else {
            caja.registrarCobroRechazado(r, liquidacion.getTotal(), medio, resultado);
        }
        return resultado;
    }

    /** @return la factura emitida en el check-out o null si la reserva aún no fue liquidada. */
    public Factura consultarFactura(String idReserva) {
        return caja.consultarFactura(obtener(idReserva));
    }

    /** Total de la estadía con la tarifa activa, servicios contratados e IGV incluido. */
    public double calcularTotalConIGV(Reserva r) {
        return caja.calcularTotalConIGV(calcularSubtotal(r));
    }

    private double calcularSubtotal(Reserva r) {
        double extras = 0;
        for (double precio : servicios.contratados(r.getId()).values()) {
            extras += precio;
        }
        return calculadoraTarifa.calcular(r.getHabitacion(), r.getCliente()) * r.getNumeroNoches() + extras;
    }

    private ReservaBuilder builderPara(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        return c.esCorporativo() ? builderCorporativo : builderIndividual;
    }

    private Reserva obtener(String idReserva) {
        Reserva r = gestorReservas.consultarReserva(idReserva);
        if (r == null) {
            throw new IllegalArgumentException("No existe la reserva " + idReserva + ".");
        }
        return r;
    }

    private static void validarFechas(LocalDate entrada, LocalDate salida) {
        if (entrada == null || salida == null) {
            throw new IllegalArgumentException("Las fechas de entrada y salida son obligatorias.");
        }
    }
}
