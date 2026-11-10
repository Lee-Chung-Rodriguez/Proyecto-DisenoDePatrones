package hotel.vista;

import hotel.singleton.ConfiguracionHotel;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Pestaña Configuración: Singleton (una sola ConfiguracionHotel para todo el sistema) y datos de la sesión. */
public final class PanelConfiguracion extends PanelModulo {

    public PanelConfiguracion(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        JButton btnProbar = new JButton("Probar Singleton");
        fila(f, null, botones(btnProbar));
        agregarFormulario(f);

        btnProbar.addActionListener(e -> ejecutar(this::probar));
        actualizar();
    }

    @Override
    public String getTitulo() {
        return "Configuración";
    }

    @Override
    public void actualizar() {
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
                + "\nAlmacenamiento de reservas: " + ctx.getModoDatos();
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
}
