package hotel.vista;

import hotel.seguridad.Usuario;
import hotel.seguridad.UsuarioRepository;
import hotel.seguridad.UsuarioRepositoryMemoria;
import hotel.seguridad.UsuarioRepositorySQL;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.Timer;

/** Pantalla de acceso (mismo flujo que LoginView de AppEmpresa); permite elegir MySQL o memoria. */
public class VentanaLogin extends JFrame {

    private final JTextField txtUsuario = new JTextField(16);
    private final JPasswordField txtClave = new JPasswordField(16);
    private final JCheckBox chkMySQL = new JCheckBox("Usar base de datos MySQL");
    private final JButton btnAceptar = new JButton("Aceptar");
    private final JButton btnSalir = new JButton("Salir");
    private final JLabel lblCargando = new JLabel("Cargando el sistema...");
    private final JProgressBar progreso = new JProgressBar();

    public VentanaLogin() {
        setTitle("ACCESO AL SISTEMA");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        setResizable(false);

        agregar(new JLabel("Usuario:"), 0, 0, 1);
        agregar(txtUsuario, 1, 0, 1);
        agregar(new JLabel("Clave:"), 0, 1, 1);
        agregar(txtClave, 1, 1, 1);
        agregar(chkMySQL, 0, 2, 2);
        agregar(btnAceptar, 0, 3, 1);
        agregar(btnSalir, 1, 3, 1);
        lblCargando.setVisible(false);
        progreso.setIndeterminate(true);
        progreso.setVisible(false);
        agregar(lblCargando, 0, 4, 2);
        agregar(progreso, 0, 5, 2);

        getRootPane().setDefaultButton(btnAceptar);
        btnAceptar.addActionListener(e -> aceptar());
        btnSalir.addActionListener(e -> System.exit(0));
        pack();
        setLocationRelativeTo(null);
    }

    private void agregar(java.awt.Component c, int x, int y, int ancho) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = ancho;
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        add(c, g);
    }

    private void aceptar() {
        boolean mysql = chkMySQL.isSelected();
        Usuario usuario;
        try {
            UsuarioRepository repo = mysql ? new UsuarioRepositorySQL() : new UsuarioRepositoryMemoria();
            usuario = repo.validar(txtUsuario.getText().trim(), new String(txtClave.getPassword()));
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Acceso denegado...");
            txtClave.setText("");
            return;
        }
        btnAceptar.setEnabled(false);
        lblCargando.setVisible(true);
        progreso.setVisible(true);
        Timer espera = new Timer(600, e -> {
            dispose();
            new VentanaPrincipal(ContextoHotel.crear(usuario, mysql)).iniciar();
        });
        espera.setRepeats(false);
        espera.start();
    }
}
