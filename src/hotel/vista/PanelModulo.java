package hotel.vista;

import hotel.seguridad.Permiso;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Base de las pestañas: formulario arriba, resultado abajo, y utilidades para armar formularios. Sin lógica de negocio. */
public abstract class PanelModulo extends JPanel {

    protected final ContextoHotel ctx;
    protected final JTextArea salida = new JTextArea();

    protected PanelModulo(ContextoHotel ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(salida);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado"));
        scroll.setPreferredSize(new Dimension(600, 260));
        add(scroll, BorderLayout.CENTER);
    }

    public abstract String getTitulo();

    /** Se invoca al abrir la pestaña, para refrescar listas compartidas. */
    public void actualizar() {
    }

    /** Indica si el usuario de la sesión tiene el permiso; la UI lo usa para ocultar o deshabilitar acciones. */
    protected boolean puede(Permiso permiso) {
        return ctx.getUsuario().tiene(permiso);
    }

    protected void mostrar(String texto) {
        salida.setText(texto);
        salida.setCaretPosition(0);
    }

    protected void mostrarError(RuntimeException e) {
        mostrar("ERROR: " + e.getMessage());
    }

    protected void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            mostrarError(e);
        }
    }

    protected void agregarFormulario(JPanel formulario) {
        JPanel contenedor = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        contenedor.add(formulario);
        add(contenedor, BorderLayout.NORTH);
    }

    protected static JPanel nuevoFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.putClientProperty("fila", 0);
        return p;
    }

    protected static void fila(JPanel formulario, String etiqueta, JComponent componente) {
        int n = (Integer) formulario.getClientProperty("fila");
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = n;
        g.insets = new Insets(3, 4, 3, 4);
        g.anchor = GridBagConstraints.WEST;
        if (etiqueta != null) {
            g.gridx = 0;
            formulario.add(new JLabel(etiqueta), g);
        }
        g.gridx = 1;
        formulario.add(componente, g);
        formulario.putClientProperty("fila", n + 1);
    }

    protected static JPanel botones(JButton... botones) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (JButton b : botones) {
            p.add(b);
        }
        return p;
    }

    protected static <T> void recargar(JComboBox<T> combo, List<T> elementos) {
        Object seleccionado = combo.getSelectedItem();
        combo.removeAllItems();
        for (T e : elementos) {
            combo.addItem(e);
        }
        if (seleccionado != null) {
            combo.setSelectedItem(seleccionado);
        }
    }

    protected static LocalDate fecha(String texto, String campo) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de " + campo + " no es válida; use AAAA-MM-DD.");
        }
    }
}
