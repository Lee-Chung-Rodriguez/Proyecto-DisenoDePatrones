package hotel.builder;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import java.time.LocalDate;

/** Lógica común de los builders concretos; cada uno solo define su validación de cliente y su solicitud final. */
abstract class ReservaBuilderBase implements ReservaBuilder {

    /** Id provisional: el definitivo (R000001, ...) lo asigna MySQL al guardar la reserva. */
    public static final String ID_PROVISIONAL = "PENDIENTE";

    private Cliente cliente;
    private Habitacion habitacion;
    private LocalDate entrada;
    private LocalDate salida;
    private int huespedes;
    private String solicitud;

    protected ReservaBuilderBase() {
        reiniciar();
    }

    protected abstract void validarCliente(Cliente c);

    protected abstract String solicitudFinal(String solicitud);

    @Override
    public ReservaBuilder conCliente(Cliente c) {
        this.cliente = c;
        return this;
    }

    @Override
    public ReservaBuilder conHabitacion(Habitacion h) {
        this.habitacion = h;
        return this;
    }

    @Override
    public ReservaBuilder conFechas(LocalDate entrada, LocalDate salida) {
        this.entrada = entrada;
        this.salida = salida;
        return this;
    }

    @Override
    public ReservaBuilder conHuespedes(int n) {
        this.huespedes = n;
        return this;
    }

    @Override
    public ReservaBuilder conSolicitudEspecial(String texto) {
        this.solicitud = texto;
        return this;
    }

    /** Valida los datos y entrega la reserva; el builder se reinicia siempre, incluso si falla, para no arrastrar datos viejos. */
    @Override
    public Reserva construir() {
        try {
            if (cliente == null) {
                throw new IllegalStateException("Falta el cliente de la reserva.");
            }
            if (habitacion == null) {
                throw new IllegalStateException("Falta la habitación de la reserva.");
            }
            if (entrada == null || salida == null) {
                throw new IllegalStateException("Faltan las fechas de entrada y salida.");
            }
            validarCliente(cliente);
            return new Reserva(ID_PROVISIONAL, cliente, habitacion,
                    entrada, salida, huespedes, solicitudFinal(solicitud));
        } finally {
            reiniciar();
        }
    }

    private void reiniciar() {
        cliente = null;
        habitacion = null;
        entrada = null;
        salida = null;
        huespedes = 1;
        solicitud = "";
    }
}
