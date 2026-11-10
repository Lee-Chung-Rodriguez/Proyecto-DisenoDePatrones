package hotel.vista;

import hotel.abstractfactory.Alojamiento;
import hotel.abstractfactory.ArmadorAlojamiento;
import hotel.abstractfactory.CategoriaEconomicaFactory;
import hotel.abstractfactory.CategoriaFamiliarFactory;
import hotel.abstractfactory.CategoriaHospedajeFactory;
import hotel.abstractfactory.CategoriaPremiumFactory;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Pestaña Categorías: Abstract Factory (habitación + kit + política de una misma categoría). */
public final class PanelCategorias extends PanelModulo {

    private final Map<String, CategoriaHospedajeFactory> categorias = new LinkedHashMap<>();
    private final JComboBox<String> cmbCategoria = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField("A-101", 8);
    private final JSpinner spnPiso = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JSpinner spnMonto = new JSpinner(new SpinnerNumberModel(1000.0, 0.0, 10000000.0, 50.0));
    private final JSpinner spnDias = new JSpinner(new SpinnerNumberModel(7, 0, 365, 1));
    private Alojamiento alojamiento;

    public PanelCategorias(ContextoHotel ctx) {
        super(ctx);
        categorias.put("Económica", new CategoriaEconomicaFactory());
        categorias.put("Familiar", new CategoriaFamiliarFactory());
        categorias.put("Premium", new CategoriaPremiumFactory());
        for (String c : categorias.keySet()) {
            cmbCategoria.addItem(c);
        }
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
        agregarFormulario(f);

        btnArmar.addActionListener(e -> ejecutar(this::armar));
        btnPenalidad.addActionListener(e -> ejecutar(this::penalidad));
        mostrar("Elija una categoría y presione Armar alojamiento.");
    }

    @Override
    public String getTitulo() {
        return "Categorías";
    }

    private void armar() {
        ArmadorAlojamiento armador = new ArmadorAlojamiento(categorias.get((String) cmbCategoria.getSelectedItem()));
        alojamiento = armador.armar(txtCodigo.getText().trim().toUpperCase(), (Integer) spnPiso.getValue());
        mostrar("Alojamiento " + cmbCategoria.getSelectedItem() + " armado:\n"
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
}
