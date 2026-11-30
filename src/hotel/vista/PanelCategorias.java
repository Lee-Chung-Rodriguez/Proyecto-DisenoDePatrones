package hotel.vista;

import hotel.abstractfactory.Alojamiento;
import hotel.abstractfactory.ArmadorAlojamiento;
import hotel.abstractfactory.CategoriaConfig;
import hotel.abstractfactory.FabricaCategorias;
import hotel.comun.TipoHabitacion;
import hotel.seguridad.Permiso;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Pestaña Categorías: Abstract Factory (habitación + kit + política de una misma categoría).
 * Las categorías se leen de MySQL; FabricaCategorias elige la familia de objetos que corresponde.
 */
public final class PanelCategorias extends PanelModulo {

    private final JComboBox<CategoriaConfig> cmbCategoria = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField("A-101", 8);
    private final JSpinner spnPiso = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JSpinner spnMonto = new JSpinner(new SpinnerNumberModel(1000.0, 0.0, 10000000.0, 50.0));
    private final JSpinner spnDias = new JSpinner(new SpinnerNumberModel(7, 0, 365, 1));
    private final JTextField txtNombre = new JTextField(16);
    private final JTextField txtDescripcion = new JTextField(24);
    private final JComboBox<String> cmbTipo = new JComboBox<>();
    private final JComboBox<String> cmbKit = new JComboBox<>(CategoriaConfig.KITS);
    private final JComboBox<String> cmbPolitica = new JComboBox<>(CategoriaConfig.POLITICAS);
    private Alojamiento alojamiento;
    private boolean cargando;

    public PanelCategorias(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Categoría:", cmbCategoria);
        fila(f, "Código:", txtCodigo);
        fila(f, "Piso:", spnPiso);
        JButton btnArmar = new JButton("Armar alojamiento");
        fila(f, null, botones(btnArmar));
        fila(f, "Monto de la reserva (S/):", spnMonto);
        fila(f, "Días de anticipación:", spnDias);
        JButton btnPenalidad = new JButton("Calcular penalidad de cancelación");
        fila(f, null, botones(btnPenalidad));
        if (puede(Permiso.CATEGORIA_GESTIONAR)) {
            fila(f, "Nombre:", txtNombre);
            fila(f, "Descripción:", txtDescripcion);
            fila(f, "Tipo de habitación:", cmbTipo);
            fila(f, "Kit de amenidades:", cmbKit);
            fila(f, "Política de cancelación:", cmbPolitica);
            JButton btnCrear = new JButton("Crear categoría");
            JButton btnActualizar = new JButton("Actualizar seleccionada");
            JButton btnEliminar = new JButton("Eliminar seleccionada");
            fila(f, null, botones(btnCrear, btnActualizar, btnEliminar));
            btnCrear.addActionListener(e -> ejecutar(this::crear));
            btnActualizar.addActionListener(e -> ejecutar(this::actualizarCategoria));
            btnEliminar.addActionListener(e -> ejecutar(this::eliminar));
            cmbCategoria.addActionListener(e -> copiarAlFormulario());
        }
        agregarFormulario(f);

        btnArmar.addActionListener(e -> ejecutar(this::armar));
        btnPenalidad.addActionListener(e -> ejecutar(this::penalidad));
        if (puede(Permiso.CATEGORIA_VER)) {
            ejecutar(this::actualizar);
        }
        mostrar("Elija una categoría y presione Armar alojamiento.");
    }

    @Override
    public String getTitulo() {
        return "Categorías";
    }

    @Override
    public void actualizar() {
        if (!puede(Permiso.CATEGORIA_VER)) {
            return;
        }
        cargando = true;
        try {
            recargar(cmbCategoria, ctx.getCategoriaRepo().listar());
            if (puede(Permiso.CATEGORIA_GESTIONAR) && puede(Permiso.HABITACION_VER)) {
                List<String> tipos = new ArrayList<>();
                for (TipoHabitacion t : ctx.getHabitacionRepo().listarTipos()) {
                    tipos.add(t.getNombre());
                }
                recargar(cmbTipo, tipos);
            }
        } finally {
            cargando = false;
        }
        copiarAlFormulario();
    }

    private CategoriaConfig categoria() {
        CategoriaConfig c = (CategoriaConfig) cmbCategoria.getSelectedItem();
        if (c == null) {
            throw new IllegalStateException("No hay categorías registradas.");
        }
        return c;
    }

    private void copiarAlFormulario() {
        CategoriaConfig c = (CategoriaConfig) cmbCategoria.getSelectedItem();
        if (cargando || c == null || !puede(Permiso.CATEGORIA_GESTIONAR)) {
            return;
        }
        txtNombre.setText(c.getNombre());
        txtDescripcion.setText(c.getDescripcion());
        cmbTipo.setSelectedItem(c.getTipoHabitacion());
        cmbKit.setSelectedItem(c.getKit());
        cmbPolitica.setSelectedItem(c.getPolitica());
    }

    private void armar() {
        CategoriaConfig c = categoria();
        ArmadorAlojamiento armador = new ArmadorAlojamiento(FabricaCategorias.para(c));
        alojamiento = armador.armar(txtCodigo.getText().trim().toUpperCase(), (Integer) spnPiso.getValue());
        mostrar("Alojamiento " + c.getNombre() + " armado:\n"
                + "Habitación: " + alojamiento.getHabitacion() + "\n"
                + "Kit: " + alojamiento.getKit() + " " + alojamiento.getKit().getContenido() + "\n"
                + "Política: " + alojamiento.getPolitica());
    }

    private void penalidad() {
        if (alojamiento == null) {
            throw new IllegalStateException("Arme primero un alojamiento.");
        }
        double monto = ((Number) spnMonto.getValue()).doubleValue();
        int dias = (Integer) spnDias.getValue();
        double penalidad = alojamiento.getPolitica().calcularPenalidad(monto, dias);
        mostrar(String.format("Política: %s%nMonto: S/ %.2f | anticipación: %d días%nPenalidad: S/ %.2f",
                alojamiento.getPolitica(), monto, dias, penalidad));
    }

    private void crear() {
        ctx.getCategoriaRepo().crear(txtNombre.getText().trim(), txtDescripcion.getText().trim(),
                (String) cmbTipo.getSelectedItem(), (String) cmbKit.getSelectedItem(),
                (String) cmbPolitica.getSelectedItem());
        actualizar();
        mostrar("Categoría creada.");
    }

    private void actualizarCategoria() {
        CategoriaConfig c = categoria();
        ctx.getCategoriaRepo().actualizar(c.getId(), txtNombre.getText().trim(), txtDescripcion.getText().trim(),
                (String) cmbTipo.getSelectedItem(), (String) cmbKit.getSelectedItem(),
                (String) cmbPolitica.getSelectedItem());
        actualizar();
        mostrar("Categoría actualizada.");
    }

    private void eliminar() {
        CategoriaConfig c = categoria();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar la categoría " + c.getNombre() + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        ctx.getCategoriaRepo().eliminar(c.getId());
        alojamiento = null;
        actualizar();
        mostrar("Categoría eliminada.");
    }
}
