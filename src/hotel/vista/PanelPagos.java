package hotel.vista;

import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Pestaña Pagos: Adapter (tarjeta o billetera digital detrás de una misma interfaz de cobro). */
public final class PanelPagos extends PanelModulo {

    private final JComboBox<String> cmbMedio = new JComboBox<>(
            new String[]{ContextoHotel.MEDIO_TARJETA, ContextoHotel.MEDIO_BILLETERA});
    private final JTextField txtDato = new JTextField("TOK-DEMO-0001", 16);
    private final JComboBox<Reserva> cmbReserva = new JComboBox<>();
    private final JSpinner spnMonto = new JSpinner(new SpinnerNumberModel(100.0, 0.0, 10000000.0, 10.0));

    public PanelPagos(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Medio de pago:", cmbMedio);
        fila(f, "Token / celular:", txtDato);
        fila(f, null, new JLabel("Token que empieza con RECHAZADA simula tarjeta rechazada; la billetera acepta hasta S/ 2000."));
        fila(f, "Reserva:", cmbReserva);
        fila(f, "Monto (S/):", spnMonto);
        JButton btnTotal = new JButton("Usar total de la reserva");
        JButton btnCobrar = new JButton("Cobrar");
        fila(f, null, botones(btnTotal, btnCobrar));
        agregarFormulario(f);

        cmbMedio.addActionListener(e -> txtDato.setText(
                ContextoHotel.MEDIO_TARJETA.equals(cmbMedio.getSelectedItem()) ? "TOK-DEMO-0001" : "987654321"));
        btnTotal.addActionListener(e -> ejecutar(this::usarTotal));
        btnCobrar.addActionListener(e -> ejecutar(this::cobrar));
        actualizar();
        mostrar("Elija el medio de pago, una reserva y el monto. El medio elegido también se usa en el check-out.");
    }

    @Override
    public String getTitulo() {
        return "Pagos";
    }

    @Override
    public void actualizar() {
        recargar(cmbReserva, ctx.getReservasSesion());
    }

    private Reserva reserva() {
        Reserva r = (Reserva) cmbReserva.getSelectedItem();
        if (r == null) {
            throw new IllegalStateException("No hay reservas; cree una en la pestaña Reservas.");
        }
        return r;
    }

    private void usarTotal() {
        spnMonto.setValue(Math.round(ctx.getFachada().calcularTotalConIGV(reserva()) * 100) / 100.0);
    }

    private void cobrar() {
        Reserva r = reserva();
        ctx.seleccionarMedioPago((String) cmbMedio.getSelectedItem(), txtDato.getText().trim());
        double monto = ((Number) spnMonto.getValue()).doubleValue();
        ResultadoPago resultado = ctx.getServicioCobros().cobrarReserva(r, monto);
        mostrar(String.format("Medio activo: %s%nCobro de S/ %.2f a la %s%n%n%s",
                cmbMedio.getSelectedItem(), monto, r, resultado));
    }
}
