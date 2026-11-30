package hotel.vista;

import hotel.seguridad.Permiso;
import hotel.seguridad.UsuarioAdminRepository;
import hotel.singleton.ConfiguracionHotel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Pestaña Configuración: Singleton (una sola ConfiguracionHotel para todo el sistema, guardada en MySQL)
 * y administración de usuarios/roles (solo quien tenga USUARIO_VER / USUARIO_GESTIONAR).
 */
public final class PanelConfiguracion extends PanelModulo {

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtMoneda = new JTextField(6);
    private final JTextField txtIgv = new JTextField(6);
    private final JTextField txtCheckIn = new JTextField(6);
    private final JTextField txtCheckOut = new JTextField(6);

    private final JComboBox<UsuarioAdminRepository.Fila> cmbUsuarios = new JComboBox<>();
    private final JTextField txtUsuario = new JTextField(12);
    private final JTextField txtNombreUsuario = new JTextField(20);
    private final JPasswordField txtClave = new JPasswordField(14);
    private final JComboBox<String> cmbRol = new JComboBox<>();
    private final JCheckBox chkActivo = new JCheckBox("Activo", true);
    private boolean cargando;

    public PanelConfiguracion(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Hotel:", txtNombre);
        fila(f, "Moneda:", txtMoneda);
        fila(f, "IGV (%):", txtIgv);
        fila(f, "Hora de check-in (HH:mm):", txtCheckIn);
        fila(f, "Hora de check-out (HH:mm):", txtCheckOut);
        JButton btnProbar = new JButton("Probar Singleton");
        JButton btnGuardar = new JButton("Guardar configuración");
        btnGuardar.setEnabled(puede(Permiso.CONFIG_EDITAR));
        fila(f, null, botones(btnGuardar, btnProbar));
        boolean editaConfig = puede(Permiso.CONFIG_EDITAR);
        for (JTextField t : new JTextField[]{txtNombre, txtMoneda, txtIgv, txtCheckIn, txtCheckOut}) {
            t.setEditable(editaConfig);
        }

        if (puede(Permiso.USUARIO_VER)) {
            fila(f, "Usuarios del sistema:", cmbUsuarios);
            fila(f, "Usuario (login):", txtUsuario);
            fila(f, "Nombre completo:", txtNombreUsuario);
            fila(f, "Contraseña (mín. 8):", txtClave);
            fila(f, "Rol:", cmbRol);
            fila(f, null, chkActivo);
            JButton btnNuevo = new JButton("Crear usuario");
            JButton btnActualizar = new JButton("Actualizar seleccionado");
            JButton btnClave = new JButton("Cambiar contraseña");
            if (puede(Permiso.USUARIO_GESTIONAR)) {
                fila(f, null, botones(btnNuevo, btnActualizar, btnClave));
            }
            btnNuevo.addActionListener(e -> ejecutar(this::crearUsuario));
            btnActualizar.addActionListener(e -> ejecutar(this::actualizarUsuario));
            btnClave.addActionListener(e -> ejecutar(this::cambiarClave));
            cmbUsuarios.addActionListener(e -> copiarUsuario());
        }
        agregarFormulario(f);

        btnGuardar.addActionListener(e -> ejecutar(this::guardarConfiguracion));
        btnProbar.addActionListener(e -> ejecutar(this::probar));
        ejecutar(this::actualizar);
    }

    @Override
    public String getTitulo() {
        return "Configuración";
    }

    @Override
    public void actualizar() {
        if (!puede(Permiso.CONFIG_VER)) {
            mostrar("Su perfil no puede ver la configuración.");
            return;
        }
        ConfiguracionHotel c = ConfiguracionHotel.getInstancia();
        txtNombre.setText(c.getNombreHotel());
        txtMoneda.setText(c.getMoneda());
        txtIgv.setText(String.valueOf(Math.round(c.getTasaIGV() * 10000) / 100.0));
        txtCheckIn.setText(c.getHoraCheckIn().toString());
        txtCheckOut.setText(c.getHoraCheckOut().toString());
        if (puede(Permiso.USUARIO_VER)) {
            cargando = true;
            try {
                recargar(cmbUsuarios, ctx.getUsuarioAdminRepo().listar());
                recargar(cmbRol, ctx.getUsuarioAdminRepo().listarRoles());
            } finally {
                cargando = false;
            }
            copiarUsuario();
        }
        mostrar(datos());
    }

    private String datos() {
        ConfiguracionHotel c = ConfiguracionHotel.getInstancia();
        return "Hotel: " + c.getNombreHotel()
                + "\nMoneda: " + c.getMoneda()
                + "\nIGV: " + Math.round(c.getTasaIGV() * 100) + " %"
                + "\nHora de check-in: " + c.getHoraCheckIn()
                + "\nHora de check-out: " + c.getHoraCheckOut()
                + "\n\nUsuario: " + ctx.getUsuario().getNombre() + " (" + ctx.getUsuario().getRol() + ")"
                + "\nBase de datos: MySQL";
    }

    private void guardarConfiguracion() {
        double igv;
        try {
            igv = Double.parseDouble(txtIgv.getText().trim().replace(',', '.')) / 100.0;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El IGV debe ser un número (por ejemplo 18).");
        }
        ConfiguracionHotel.getInstancia().actualizar(ctx.getUsuario(), txtNombre.getText().trim(),
                txtMoneda.getText().trim(), igv, txtCheckIn.getText(), txtCheckOut.getText());
        actualizar();
        salida.append("\n\nConfiguración guardada en la base de datos.");
    }

    private void probar() {
        ConfiguracionHotel a = ConfiguracionHotel.getInstancia();
        ConfiguracionHotel b = ConfiguracionHotel.getInstancia();
        mostrar("Se pidió la configuración dos veces.\n"
                + "Primera:  " + System.identityHashCode(a)
                + "\nSegunda:  " + System.identityHashCode(b)
                + "\n¿Es el mismo objeto?: " + (a == b)
                + "\n\n" + datos());
    }

    private UsuarioAdminRepository.Fila usuarioElegido() {
        UsuarioAdminRepository.Fila u = (UsuarioAdminRepository.Fila) cmbUsuarios.getSelectedItem();
        if (u == null) {
            throw new IllegalStateException("Elija un usuario de la lista.");
        }
        return u;
    }

    private void copiarUsuario() {
        UsuarioAdminRepository.Fila u = (UsuarioAdminRepository.Fila) cmbUsuarios.getSelectedItem();
        if (cargando || u == null) {
            return;
        }
        txtUsuario.setText(u.usuario);
        txtNombreUsuario.setText(u.nombre);
        cmbRol.setSelectedItem(u.rol);
        chkActivo.setSelected(u.activo);
        txtClave.setText("");
    }

    private void crearUsuario() {
        ctx.getUsuarioAdminRepo().crear(txtUsuario.getText().trim(), txtNombreUsuario.getText().trim(),
                new String(txtClave.getPassword()), (String) cmbRol.getSelectedItem());
        txtClave.setText("");
        actualizar();
        mostrar("Usuario creado.");
    }

    private void actualizarUsuario() {
        UsuarioAdminRepository.Fila u = usuarioElegido();
        ctx.getUsuarioAdminRepo().actualizar(u.id, txtNombreUsuario.getText().trim(),
                (String) cmbRol.getSelectedItem(), chkActivo.isSelected());
        actualizar();
        mostrar("Usuario actualizado.");
    }

    private void cambiarClave() {
        UsuarioAdminRepository.Fila u = usuarioElegido();
        ctx.getUsuarioAdminRepo().cambiarClave(u.id, new String(txtClave.getPassword()));
        txtClave.setText("");
        mostrar("Contraseña de " + u.usuario + " actualizada (se guarda con PBKDF2).");
    }
}
