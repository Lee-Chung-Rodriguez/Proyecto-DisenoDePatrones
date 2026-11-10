package hotel.vista;

import hotel.comun.Reserva;
import hotel.decorator.DesayunoDecorator;
import hotel.decorator.EstacionamientoDecorator;
import hotel.decorator.EstadiaBasica;
import hotel.decorator.LavanderiaDecorator;
import hotel.decorator.ServicioHospedaje;
import hotel.decorator.SpaDecorator;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;

/** Pestaña Servicios: Decorator (se suman servicios extra sobre la estadía básica de una reserva). */
public final class PanelServicios extends PanelModulo {

    private final JComboBox<Reserva> cmbReserva = new JComboBox<>();
    private final JCheckBox chkDesayuno = new JCheckBox("Desayuno (S/ 30)");
    private final JCheckBox chkSpa = new JCheckBox("Spa (S/ 120)");
    private final JCheckBox chkEstacionamiento = new JCheckBox("Estacionamiento (S/ 40)");
    private final JCheckBox chkLavanderia = new JCheckBox("Lavandería (S/ 35)");

    public PanelServicios(ContextoHotel ctx) {
        super(ctx);
        JPanel f = nuevoFormulario();
        fila(f, "Reserva:", cmbReserva);
        fila(f, "Servicios extra:", chkDesayuno);
        fila(f, null, chkSpa);
        fila(f, null, chkEstacionamiento);
        fila(f, null, chkLavanderia);
        JButton btnCalcular = new JButton("Calcular costo");
        fila(f, null, botones(btnCalcular));
        agregarFormulario(f);

        btnCalcular.addActionListener(e -> ejecutar(this::calcular));
        actualizar();
        mostrar("Elija una reserva (créela en la pestaña Reservas) y marque los servicios.");
    }

    @Override
    public String getTitulo() {
        return "Servicios";
    }

    @Override
    public void actualizar() {
        recargar(cmbReserva, ctx.getReservasSesion());
    }

    private void calcular() {
        Reserva r = (Reserva) cmbReserva.getSelectedItem();
        if (r == null) {
            throw new IllegalStateException("No hay reservas; cree una en la pestaña Reservas.");
        }
        ServicioHospedaje servicio = new EstadiaBasica(r);
        StringBuilder detalle = new StringBuilder(String.format("Estadía básica: S/ %.2f%n", servicio.getCosto()));
        if (chkDesayuno.isSelected()) {
            servicio = new DesayunoDecorator(servicio);
        }
        if (chkSpa.isSelected()) {
            servicio = new SpaDecorator(servicio);
        }
        if (chkEstacionamiento.isSelected()) {
            servicio = new EstacionamientoDecorator(servicio);
        }
        if (chkLavanderia.isSelected()) {
            servicio = new LavanderiaDecorator(servicio);
        }
        detalle.append(servicio.getDescripcion()).append(String.format("%nCosto total: S/ %.2f (sin IGV)", servicio.getCosto()));
        mostrar(detalle.toString());
    }
}
