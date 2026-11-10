package hotel.vista;

import hotel.comun.Habitacion;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Pestaña Habitaciones: Factory Method (crear por tipo) + Composite (estructura y totales del hotel). */
public final class PanelHabitaciones extends PanelModulo {

    private final JComboBox<String> cmbTipo = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField("104", 8);
    private final JSpinner spnPiso = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));

    public PanelHabitaciones(ContextoHotel ctx) {
        super(ctx);
        for (String tipo : ctx.getTiposHabitacion()) {
            cmbTipo.addItem(tipo);
        }
        JPanel f = nuevoFormulario();
        fila(f, "Tipo:", cmbTipo);
        fila(f, "Código:", txtCodigo);
        fila(f, "Piso:", spnPiso);
        JButton btnRegistrar = new JButton("Registrar habitación");
        JButton btnEstructura = new JButton("Ver estructura del hotel");
        fila(f, null, botones(btnRegistrar, btnEstructura));
        agregarFormulario(f);

        btnRegistrar.addActionListener(e -> ejecutar(this::registrar));
        btnEstructura.addActionListener(e -> ejecutar(() -> mostrar(resumen())));
        mostrar(resumen());
    }

    @Override
    public String getTitulo() {
        return "Habitaciones";
    }

    @Override
    public void actualizar() {
        mostrar(resumen());
    }

    private void registrar() {
        Habitacion h = ctx.registrarHabitacion((String) cmbTipo.getSelectedItem(),
                txtCodigo.getText(), (Integer) spnPiso.getValue());
        mostrar("Habitación registrada: " + h + "\n\n" + resumen());
    }

    private String resumen() {
        return ctx.getHotel().describirEstructura(0)
                + String.format("%nTotal: %d habitaciones | capacidad %d personas | ingreso potencial S/ %.2f por noche",
                        ctx.getHotel().contarHabitaciones(), ctx.getHotel().calcularCapacidad(),
                        ctx.getHotel().calcularIngresoPotencial());
    }
}
