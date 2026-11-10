package hotel.vista;

import hotel.prototype.PaqueteEstadia;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Pestaña Paquetes: Prototype (clonar una plantilla, ajustarla y comprobar que la original no cambia). */
public final class PanelPaquetes extends PanelModulo {

    private final JComboBox<String> cmbClave = new JComboBox<>();
    private final JSpinner spnNoches = new JSpinner(new SpinnerNumberModel(1, 1, 60, 1));
    private final JSpinner spnDescuento = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
    private final JTextField txtServicio = new JTextField(16);
    private final JTextField txtNuevaClave = new JTextField("MI_PAQUETE", 12);
    private PaqueteEstadia clon;

    public PanelPaquetes(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Plantilla:", cmbClave);
        JButton btnClonar = new JButton("Obtener clon");
        fila(f, null, botones(btnClonar));
        fila(f, "Noches del clon:", spnNoches);
        fila(f, "Descuento del clon (%):", spnDescuento);
        fila(f, "Servicio a agregar:", txtServicio);
        JButton btnAplicar = new JButton("Aplicar cambios al clon");
        fila(f, null, botones(btnAplicar));
        fila(f, "Guardar clon como plantilla:", txtNuevaClave);
        JButton btnGuardar = new JButton("Guardar en el catálogo");
        fila(f, null, botones(btnGuardar));
        agregarFormulario(f);

        btnClonar.addActionListener(e -> ejecutar(this::clonar));
        btnAplicar.addActionListener(e -> ejecutar(this::aplicar));
        btnGuardar.addActionListener(e -> ejecutar(this::guardar));
        actualizar();
        mostrar("Elija una plantilla y presione Obtener clon.");
    }

    @Override
    public String getTitulo() {
        return "Paquetes";
    }

    @Override
    public void actualizar() {
        List<String> claves = new ArrayList<>(ctx.getCatalogoPaquetes().getClaves());
        Collections.sort(claves);
        recargar(cmbClave, claves);
    }

    private String claveElegida() {
        String clave = (String) cmbClave.getSelectedItem();
        if (clave == null) {
            throw new IllegalStateException("El catálogo no tiene plantillas.");
        }
        return clave;
    }

    private void clonar() {
        clon = ctx.getCatalogoPaquetes().obtenerClon(claveElegida());
        spnNoches.setValue(clon.getNoches());
        spnDescuento.setValue((int) Math.round(clon.getDescuento() * 100));
        mostrarComparacion();
    }

    private void aplicar() {
        if (clon == null) {
            throw new IllegalStateException("Obtenga primero un clon.");
        }
        clon.setNoches((Integer) spnNoches.getValue());
        clon.setDescuento(((Integer) spnDescuento.getValue()) / 100.0);
        if (!txtServicio.getText().isBlank()) {
            clon.agregarServicio(txtServicio.getText().trim());
            txtServicio.setText("");
        }
        mostrarComparacion();
    }

    private void guardar() {
        if (clon == null) {
            throw new IllegalStateException("Obtenga primero un clon.");
        }
        String clave = txtNuevaClave.getText().trim().toUpperCase();
        ctx.getCatalogoPaquetes().registrar(clave, clon);
        actualizar();
        cmbClave.setSelectedItem(clave);
        mostrar("Plantilla " + clave + " guardada en el catálogo (se guardó una copia del clon).");
    }

    private void mostrarComparacion() {
        mostrar("CLON (el que usted modifica):\n  " + clon
                + "\n\nPLANTILLA ORIGINAL (no cambia):\n  " + ctx.getCatalogoPaquetes().obtenerClon(claveElegida()));
    }
}
