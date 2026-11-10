package hotel.vista;

import hotel.facade.HotelFacade;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ventana principal: un solo JFrame con una pestaña por módulo; cada pestaña ejecuta un patrón en vivo. */
public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestanas = new JTabbedPane();
    private final HotelFacade fachada;

    public VentanaPrincipal(ContextoHotel ctx) {
        this.fachada = ctx.getFachada();
        setTitle("Sistema de Gestión de Hospedaje - " + ctx.getHotel().getNombre());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 640));
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JLabel cabecera = new JLabel("  Usuario: " + ctx.getUsuario().getNombre()
                + " (" + ctx.getUsuario().getRol() + ")   |   Datos: " + ctx.getModoDatos());
        cabecera.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(cabecera, BorderLayout.NORTH);

        PanelModulo[] paneles = {
            new PanelReservas(ctx), new PanelHabitaciones(ctx), new PanelCategorias(ctx),
            new PanelPaquetes(ctx), new PanelServicios(ctx), new PanelPagos(ctx), new PanelConfiguracion(ctx)
        };
        for (PanelModulo p : paneles) {
            pestanas.addTab(p.getTitulo(), p);
        }
        pestanas.addChangeListener(e -> ((PanelModulo) pestanas.getSelectedComponent()).actualizar());
        add(pestanas, BorderLayout.CENTER);

        JMenuBar barra = new JMenuBar();
        JMenu sesion = new JMenu("Sesión");
        JMenuItem cerrar = new JMenuItem("Cerrar sesión");
        JMenuItem salir = new JMenuItem("Salir");
        cerrar.addActionListener(e -> {
            dispose();
            new VentanaLogin().setVisible(true);
        });
        salir.addActionListener(e -> System.exit(0));
        sesion.add(cerrar);
        sesion.add(salir);
        barra.add(sesion);
        setJMenuBar(barra);
    }

    public HotelFacade getFachada() {
        return fachada;
    }

    public void iniciar() {
        setVisible(true);
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new VentanaLogin().setVisible(true));
    }
}
