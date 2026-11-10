package hotel.facade;

import hotel.adapter.ServicioCobros;
import hotel.builder.DirectorReservas;
import hotel.builder.ReservaBuilder;
import hotel.builder.ReservaBuilderCorporativo;
import hotel.builder.ReservaBuilderIndividual;
import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.solid.dip.GestorReservas;
import hotel.solid.ocp.CalculadoraTarifa;
import hotel.solid.srp.Caja;
import hotel.solid.srp.Recepcion;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Facade: interfaz única para reservar, hacer check-in y check-out; coordina los subsistemas internos. */
public class HotelFacade {

    private final GestorReservas gestorReservas;
    private final Recepcion recepcion;
    private final Caja caja;
    private final CalculadoraTarifa calculadoraTarifa;
    private final ServicioCobros servicioCobros;
    private final DirectorReservas directorReservas;
    private final ReservaBuilder builderIndividual = new ReservaBuilderIndividual();
    private final ReservaBuilder builderCorporativo = new ReservaBuilderCorporativo();

    public HotelFacade(GestorReservas gestorReservas, Recepcion recepcion, Caja caja,
                       CalculadoraTarifa calculadoraTarifa, ServicioCobros servicioCobros,
                       DirectorReservas directorReservas) {
        if (gestorReservas == null || recepcion == null || caja == null || calculadoraTarifa == null
                || servicioCobros == null || directorReservas == null) {
            throw new IllegalArgumentException("La fachada requiere todos sus subsistemas.");
        }
        this.gestorReservas = gestorReservas;
        this.recepcion = recepcion;
        this.caja = caja;
        this.calculadoraTarifa = calculadoraTarifa;
        this.servicioCobros = servicioCobros;
        this.directorReservas = directorReservas;
    }

    /** Reserva rápida: un huésped y sin solicitud especial. */
    public Reserva reservarHabitacion(Cliente c, Habitacion h, LocalDate entrada, LocalDate salida) {
        validarFechas(entrada, salida);
        directorReservas.setBuilder(builderPara(c));
        int noches = (int) ChronoUnit.DAYS.between(entrada, salida);
        Reserva r = directorReservas.reservaRapida(c, h, entrada, noches);
        gestorReservas.crearReserva(r);
        return r;
    }

    /** Reserva completa con número de huéspedes y solicitud especial. */
    public Reserva reservarHabitacion(Cliente c, Habitacion h, LocalDate entrada, LocalDate salida,
                                      int huespedes, String solicitud) {
        validarFechas(entrada, salida);
        directorReservas.setBuilder(builderPara(c));
        Reserva r = directorReservas.reservaCompleta(c, h, entrada, salida, huespedes, solicitud);
        gestorReservas.crearReserva(r);
        return r;
    }

    public Reserva consultarReserva(String idReserva) {
        return gestorReservas.consultarReserva(idReserva);
    }

    public void realizarCheckIn(String idReserva) {
        Reserva r = obtener(idReserva);
        recepcion.registrarEntrada(r.getCliente());
    }

    /** Cobra la estadía con la tarifa activa más IGV; solo si el pago se aprueba registra la salida y factura. */
    public ResultadoPago realizarCheckOut(String idReserva) {
        Reserva r = obtener(idReserva);
        if (!recepcion.estaAlojado(r.getCliente())) {
            throw new IllegalStateException(r.getCliente().getNombre() + " no tiene una entrada registrada.");
        }
        double subtotal = calcularSubtotal(r);
        ResultadoPago resultado = servicioCobros.cobrarReserva(r, caja.calcularTotalConIGV(subtotal));
        if (resultado.isAprobado()) {
            recepcion.registrarSalida(r.getCliente());
            caja.generarFactura(r, subtotal);
        }
        return resultado;
    }

    /** Total de la estadía con la tarifa activa e IGV incluido. */
    public double calcularTotalConIGV(Reserva r) {
        return caja.calcularTotalConIGV(calcularSubtotal(r));
    }

    private double calcularSubtotal(Reserva r) {
        return calculadoraTarifa.calcular(r.getHabitacion(), r.getCliente()) * r.getNumeroNoches();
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
