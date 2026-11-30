package hotel.vista;

import hotel.comun.ServicioCatalogo;
import hotel.comun.Reserva;
import hotel.decorator.DesayunoDecorator;
import hotel.decorator.EstacionamientoDecorator;
import hotel.decorator.EstadiaBasica;
import hotel.decorator.LavanderiaDecorator;
import hotel.decorator.ServicioExtraDecorator;
import hotel.decorator.ServicioHospedaje;
import hotel.decorator.SpaDecorator;
import hotel.seguridad.Permiso;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Pestaña Servicios: Decorator (se suman servicios extra sobre la estadía básica de una reserva).
 * Los servicios y sus precios salen de la tabla servicios; los contratados se guardan en reserva_servicio.
 */
public final class PanelServicios extends PanelModulo {

    private final JComboBox<Reserva> cmbReserva = new JComboBox<>();
    private final JPanel panelChecks = new JPanel();
    private final Map<JCheckBox, ServicioCatalogo> checks = new LinkedHashMap<>();
    private final JButton btnContratar = new JButton("Contratar a la reserva");
    private final JComboBox<ServicioCatalogo> cmbCatalogo = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField(12);
    private final JTextField txtNombre = new JTextField(16);
    private final JSpinner spnPrecio = new JSpinner(new SpinnerNumberModel(10.0, 0.0, 100000.0, 5.0));
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private boolean cargando;

    public PanelServicios(ContextoHotel ctx) {
        super(ctx);
        panelChecks.setLayout(new BoxLayout(panelChecks, BoxLayout.Y_AXIS));
        JPanel f = nuevoFormulario();
        fila(f, "Reserva:", cmbReserva);
        fila(f, "Servicios extra:", panelChecks);
        JButton btnCalcular = new JButton("Calcular costo");
        fila(f, null, botones(btnCalcular, btnContratar));
        if (puede(Permiso.SERVICIO_GESTIONAR)) {
            fila(f, "Catálogo (administrar):", cmbCatalogo);
            fila(f, "Código:", txtCodigo);
            fila(f, "Nombre:", txtNombre);
            fila(f, "Precio (S/):", spnPrecio);
            fila(f, null, chkActivo);
            JButton btnCrear = new JButton("Crear servicio");
            JButton btnActualizar = new JButton("Actualizar seleccionado");
            JButton btnEliminar = new JButton("Eliminar seleccionado");
            fila(f, null, botones(btnCrear, btnActualizar, btnEliminar));
            btnCrear.addActionListener(e -> ejecutar(this::crear));
            btnActualizar.addActionListener(e -> ejecutar(this::actualizarServicio));
            btnEliminar.addActionListener(e -> ejecutar(this::eliminar));
            cmbCatalogo.addActionListener(e -> copiarSeleccionAlFormulario());
        }
        agregarFormulario(f);

        btnContratar.setEnabled(puede(Permiso.SERVICIO_ASIGNAR));
        btnCalcular.addActionListener(e -> ejecutar(this::calcular));
        btnContratar.addActionListener(e -> ejecutar(this::contratar));
        cmbReserva.addActionListener(e -> ejecutar(this::marcarContratados));
        if (puede(Permiso.SERVICIO_VER) && puede(Permiso.RESERVA_VER)) {
            ejecutar(this::actualizar);
        }
        mostrar("Elija una reserva (créela en la pestaña Reservas) y marque los servicios.");
    }

    @Override
    public String getTitulo() {
        return "Servicios";
    }

    @Override
    public void actualizar() {
        if (!puede(Permiso.SERVICIO_VER) || !puede(Permiso.RESERVA_VER)) {
            return;
        }
        cargando = true;
        try {
            recargar(cmbReserva, ctx.getFachada().listarReservas());
            List<ServicioCatalogo> catalogo = ctx.getServicioRepo().listar(false);
            panelChecks.removeAll();
            checks.clear();
            for (ServicioCatalogo s : catalogo) {
                JCheckBox c = new JCheckBox(String.format("%s (S/ %.2f)%s", s.getNombre(), s.getPrecio(),
                        s.isActivo() ? "" : " [inactivo]"));
                checks.put(c, s);
                panelChecks.add(c);
            }
            if (puede(Permiso.SERVICIO_GESTIONAR)) {
                recargar(cmbCatalogo, catalogo);
            }
            panelChecks.revalidate();
            panelChecks.repaint();
        } finally {
            cargando = false;
        }
        marcarContratados();
    }

    private void marcarContratados() {
        if (cargando) {
            return;
        }
        Reserva r = (Reserva) cmbReserva.getSelectedItem();
        Map<Integer, Double> contratados = r == null ? Map.of() : ctx.getServicioRepo().contratados(r.getId());
        for (Map.Entry<JCheckBox, ServicioCatalogo> e : checks.entrySet()) {
            boolean contratado = contratados.containsKey(e.getValue().getId());
            e.getKey().setSelected(contratado);
            // un servicio dado de baja solo puede quitarse de las reservas que ya lo tenían
            e.getKey().setEnabled(e.getValue().isActivo() || contratado);
        }
    }

    private Reserva reserva() {
        Reserva r = (Reserva) cmbReserva.getSelectedItem();
        if (r == null) {
            throw new IllegalStateException("No hay reservas; cree una en la pestaña Reservas.");
        }
        return r;
    }

    private List<ServicioCatalogo> seleccionados() {
        List<ServicioCatalogo> lista = new ArrayList<>();
        for (Map.Entry<JCheckBox, ServicioCatalogo> e : checks.entrySet()) {
            if (e.getKey().isSelected()) {
                lista.add(e.getValue());
            }
        }
        return lista;
    }

    /** Decorator: cada servicio marcado envuelve al anterior; el precio sale del catálogo en MySQL. */
    private static ServicioHospedaje decorar(ServicioHospedaje base, ServicioCatalogo s) {
        switch (s.getCodigo().toUpperCase()) {
            case "DESAYUNO":
                return new DesayunoDecorator(base, s.getPrecio());
            case "SPA":
                return new SpaDecorator(base, s.getPrecio());
            case "ESTACIONAMIENTO":
                return new EstacionamientoDecorator(base, s.getPrecio());
            case "LAVANDERIA":
                return new LavanderiaDecorator(base, s.getPrecio());
            default:
                return new ServicioExtraDecorator(base, s.getNombre(), s.getPrecio());
        }
    }

    private void calcular() {
        Reserva r = reserva();
        ServicioHospedaje servicio = new EstadiaBasica(r);
        StringBuilder detalle = new StringBuilder(String.format("Estadía básica: S/ %.2f%n", servicio.getCosto()));
        for (ServicioCatalogo s : seleccionados()) {
            servicio = decorar(servicio, s);
        }
        detalle.append(servicio.getDescripcion()).append(String.format("%nCosto total: S/ %.2f (sin IGV)", servicio.getCosto()));
        mostrar(detalle.toString());
    }

    private void contratar() {
        Reserva r = reserva();
        List<ServicioCatalogo> sel = seleccionados();
        ctx.getServicioRepo().contratar(r.getId(), sel);
        calcular();
        salida.append("\n\nServicios guardados en la reserva " + r.getId() + " (" + sel.size()
                + "). Se cobrarán en el check-out.");
    }

    private void copiarSeleccionAlFormulario() {
        ServicioCatalogo s = (ServicioCatalogo) cmbCatalogo.getSelectedItem();
        if (s != null) {
            txtCodigo.setText(s.getCodigo());
            txtNombre.setText(s.getNombre());
            spnPrecio.setValue(s.getPrecio());
            chkActivo.setSelected(s.isActivo());
        }
    }

    private void crear() {
        ctx.getServicioRepo().crear(txtCodigo.getText().trim().toUpperCase(), txtNombre.getText().trim(),
                ((Number) spnPrecio.getValue()).doubleValue());
        actualizar();
        mostrar("Servicio creado en el catálogo.");
    }

    private void actualizarServicio() {
        ServicioCatalogo s = (ServicioCatalogo) cmbCatalogo.getSelectedItem();
        if (s == null) {
            throw new IllegalStateException("Elija un servicio del catálogo.");
        }
        ctx.getServicioRepo().actualizar(s.getId(), txtNombre.getText().trim(),
                ((Number) spnPrecio.getValue()).doubleValue(), chkActivo.isSelected());
        actualizar();
        mostrar("Servicio actualizado. Las reservas que ya lo contrataron conservan el precio anterior.");
    }

    private void eliminar() {
        ServicioCatalogo s = (ServicioCatalogo) cmbCatalogo.getSelectedItem();
        if (s == null) {
            throw new IllegalStateException("Elija un servicio del catálogo.");
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el servicio " + s.getNombre() + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        ctx.getServicioRepo().eliminar(s.getId());
        actualizar();
        mostrar("Servicio eliminado.");
    }
}
