package hotel.vista;

import hotel.comun.Factura;
import hotel.comun.PagoRegistrado;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.seguridad.Permiso;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Pestaña Pagos: Adapter (tarjeta o billetera digital detrás de una misma interfaz de cobro).
 * Cada cobro, aprobado o rechazado, queda registrado en la tabla pagos.
 */
public final class PanelPagos extends PanelModulo {

    private final JComboBox<String> cmbMedio = new JComboBox<>(
            new String[]{ContextoHotel.MEDIO_TARJETA, ContextoHotel.MEDIO_BILLETERA});
    private final JTextField txtDato = new JTextField("TOK-DEMO-0001", 16);
    private final JComboBox<Reserva> cmbReserva = new JComboBox<>();
    private final JSpinner spnMonto = new JSpinner(new SpinnerNumberModel(100.0, 0.0, 10000000.0, 10.0));
    private final JButton btnCobrar = new JButton("Cobrar");

    public PanelPagos(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Medio de pago:", cmbMedio);
        fila(f, "Token / celular:", txtDato);
        fila(f, null, new JLabel("Token que empieza con RECHAZADA simula tarjeta rechazada; la billetera acepta hasta S/ 2000."));
        fila(f, "Reserva:", cmbReserva);
        fila(f, "Monto (S/):", spnMonto);
        JButton btnTotal = new JButton("Usar total de la reserva");
        JButton btnHistorial = new JButton("Ver pagos y factura");
        fila(f, null, botones(btnTotal, btnCobrar, btnHistorial));
        agregarFormulario(f);

        btnCobrar.setEnabled(puede(Permiso.PAGO_REGISTRAR));
        btnHistorial.setEnabled(puede(Permiso.PAGO_VER));
        cmbMedio.addActionListener(e -> txtDato.setText(
                ContextoHotel.MEDIO_TARJETA.equals(cmbMedio.getSelectedItem()) ? "TOK-DEMO-0001" : "987654321"));
        btnTotal.addActionListener(e -> ejecutar(this::usarTotal));
        btnCobrar.addActionListener(e -> ejecutar(this::cobrar));
        btnHistorial.addActionListener(e -> ejecutar(this::historial));
        if (puede(Permiso.RESERVA_VER)) {
            ejecutar(this::actualizar);
        }
        mostrar("Elija el medio de pago, una reserva y el monto. El medio elegido también se usa en el check-out.");
    }

    @Override
    public String getTitulo() {
        return "Pagos";
    }

    @Override
    public void actualizar() {
        if (puede(Permiso.RESERVA_VER)) {
            recargar(cmbReserva, ctx.getFachada().listarReservas());
        }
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
        double monto = ((Number) spnMonto.getValue()).doubleValue();
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        String medio = (String) cmbMedio.getSelectedItem();
        ctx.seleccionarMedioPago(medio, txtDato.getText().trim());
        ResultadoPago resultado = ctx.getServicioCobros().cobrarReserva(r, monto);
        ctx.getPagoRepo().registrar(r.getId(), monto, ctx.getServicioCobros().getMedio(), resultado);
        mostrar(String.format("Medio activo: %s%nCobro de S/ %.2f a la %s%n%n%s%n%nEl intento quedó registrado en la base de datos.",
                medio, monto, r, resultado));
    }

    private void historial() {
        Reserva r = reserva();
        StringBuilder sb = new StringBuilder("Pagos registrados (más recientes primero):\n");
        List<PagoRegistrado> pagos = ctx.getPagoRepo().listarPagos();
        int n = 0;
        for (PagoRegistrado p : pagos) {
            if (p.getIdReserva().equals(r.getId())) {
                sb.append("  ").append(p).append('\n');
                n++;
            }
        }
        if (n == 0) {
            sb.append("  (la reserva ").append(r.getId()).append(" no tiene pagos)\n");
        }
        Factura fac = ctx.getPagoRepo().buscarFactura(r.getId());
        sb.append('\n').append(fac == null ? "Sin factura emitida (se emite en el check-out)." : fac.toString());
        mostrar(sb.toString());
    }
}
