package hotel.vista;

import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.solid.ocp.PrecioConvenioCorporativo;
import hotel.solid.ocp.PrecioPromocion;
import hotel.solid.ocp.PrecioTemporadaAlta;
import hotel.solid.ocp.ReglaPrecio;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Pestaña Reservas: Builder (reserva) + Facade (reservar, check-in, check-out) + tarifas (OCP). */
public final class PanelReservas extends PanelModulo {

    private static final String[] TARIFAS = {
        "Estándar (precio base)", "Temporada alta (+30 %)", "Convenio corporativo (-15 %)", "Promoción (-10 %)"
    };

    private final JTextField txtIdCliente = new JTextField("C001", 10);
    private final JTextField txtNombre = new JTextField("Ana Torres", 18);
    private final JCheckBox chkCorporativo = new JCheckBox("Cliente corporativo");
    private final JComboBox<Habitacion> cmbHabitacion = new JComboBox<>();
    private final JTextField txtEntrada = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final JTextField txtSalida = new JTextField(LocalDate.now().plusDays(3).toString(), 10);
    private final JSpinner spnHuespedes = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JTextField txtSolicitud = new JTextField(22);
    private final JComboBox<String> cmbTarifa = new JComboBox<>(TARIFAS);
    private final JComboBox<Reserva> cmbReserva = new JComboBox<>();

    public PanelReservas(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Id del cliente:", txtIdCliente);
        fila(f, "Nombre:", txtNombre);
        fila(f, null, chkCorporativo);
        fila(f, "Habitación:", cmbHabitacion);
        fila(f, "Entrada (AAAA-MM-DD):", txtEntrada);
        fila(f, "Salida (AAAA-MM-DD):", txtSalida);
        fila(f, "Huéspedes:", spnHuespedes);
        fila(f, "Solicitud especial:", txtSolicitud);
        fila(f, "Tarifa activa:", cmbTarifa);
        JButton btnReservar = new JButton("Reservar");
        fila(f, null, botones(btnReservar));
        fila(f, "Reserva:", cmbReserva);
        JButton btnCheckIn = new JButton("Check-in");
        JButton btnCheckOut = new JButton("Check-out y cobro");
        fila(f, null, botones(btnCheckIn, btnCheckOut));
        agregarFormulario(f);

        cmbTarifa.addActionListener(e -> ejecutar(this::cambiarTarifa));
        btnReservar.addActionListener(e -> ejecutar(this::reservar));
        btnCheckIn.addActionListener(e -> ejecutar(this::checkIn));
        btnCheckOut.addActionListener(e -> ejecutar(this::checkOut));
        actualizar();
        mostrar("Complete los datos y presione Reservar.");
    }

    @Override
    public String getTitulo() {
        return "Reservas";
    }

    @Override
    public void actualizar() {
        recargar(cmbHabitacion, ctx.getHabitaciones());
        recargar(cmbReserva, ctx.getReservasSesion());
    }

    private void cambiarTarifa() {
        ReglaPrecio regla;
        switch (cmbTarifa.getSelectedIndex()) {
            case 1:
                regla = new PrecioTemporadaAlta();
                break;
            case 2:
                regla = new PrecioConvenioCorporativo();
                break;
            case 3:
                regla = new PrecioPromocion();
                break;
            default:
                regla = (h, c) -> h.getPrecioBase();
        }
        ctx.getCalculadoraTarifa().setRegla(regla);
        mostrar("Tarifa activa: " + cmbTarifa.getSelectedItem()
                + "\nSe aplicará en el check-out y en el total estimado de las nuevas reservas.");
    }

    private void reservar() {
        Cliente cliente = new Cliente(txtIdCliente.getText().trim(), txtNombre.getText().trim(),
                chkCorporativo.isSelected());
        Habitacion habitacion = (Habitacion) cmbHabitacion.getSelectedItem();
        if (habitacion == null) {
            throw new IllegalStateException("No hay habitaciones; registre una en la pestaña Habitaciones.");
        }
        Reserva r = ctx.getFachada().reservarHabitacion(cliente, habitacion,
                fecha(txtEntrada.getText(), "entrada"), fecha(txtSalida.getText(), "salida"),
                (Integer) spnHuespedes.getValue(), txtSolicitud.getText().trim());
        ctx.getReservasSesion().add(r);
        actualizar();
        cmbReserva.setSelectedItem(r);
        mostrar("Reserva creada con el builder " + (cliente.esCorporativo() ? "corporativo" : "individual")
                + ":\n" + r
                + "\nHuéspedes: " + r.getNumeroHuespedes()
                + "\nSolicitud: " + (r.getSolicitudEspecial().isEmpty() ? "(ninguna)" : r.getSolicitudEspecial())
                + String.format("%nTotal estimado con IGV: S/ %.2f", ctx.getFachada().calcularTotalConIGV(r)));
    }

    private Reserva reservaSeleccionada() {
        Reserva r = (Reserva) cmbReserva.getSelectedItem();
        if (r == null) {
            throw new IllegalStateException("Seleccione una reserva.");
        }
        return r;
    }

    private void checkIn() {
        Reserva r = reservaSeleccionada();
        ctx.getFachada().realizarCheckIn(r.getId());
        mostrar("Check-in registrado para " + r.getCliente().getNombre() + " en la habitación "
                + r.getHabitacion().getCodigo() + ".");
    }

    private void checkOut() {
        Reserva r = reservaSeleccionada();
        ResultadoPago pago = ctx.getFachada().realizarCheckOut(r.getId());
        List<String> facturas = ctx.getCaja().getFacturas();
        if (pago.isAprobado()) {
            mostrar("Check-out realizado.\n" + pago + "\n\nFactura:\n" + facturas.get(facturas.size() - 1));
        } else {
            mostrar("El pago fue rechazado; el huésped sigue alojado.\n" + pago
                    + "\nCambie el medio de pago en la pestaña Pagos y reintente.");
        }
    }
}
