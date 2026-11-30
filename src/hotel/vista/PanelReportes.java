package hotel.vista;

import hotel.reportes.GeneradorReportes;
import hotel.reportes.ReporteHotel;
import java.awt.Desktop;
import java.io.File;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/**
 * Pestaña Reportes: el usuario elige un reporte y, según el caso, un rango de fechas, un día o un ID de reserva.
 * Los PDF se guardan en la carpeta HotelReportes del usuario de Windows y se abren al terminar.
 */
public final class PanelReportes extends PanelModulo {

    private final JComboBox<ReporteHotel> cmbReporte = new JComboBox<>(ReporteHotel.values());
    private final JTextField txtDesde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtHasta = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtReserva = new JTextField("R000001", 12);
    private final JButton btnGenerar = new JButton("Generar PDF");

    public PanelReportes(ContextoHotel ctx) {
        super(ctx);
        var f = nuevoFormulario();
        fila(f, "Reporte:", cmbReporte);
        fila(f, "Fecha desde / día (AAAA-MM-DD):", txtDesde);
        fila(f, "Fecha hasta (AAAA-MM-DD):", txtHasta);
        fila(f, "ID de reserva:", txtReserva);
        fila(f, null, botones(btnGenerar));
        agregarFormulario(f);

        cmbReporte.addActionListener(e -> aplicarCampos());
        btnGenerar.addActionListener(e -> ejecutar(this::generar));
        aplicarCampos();
    }

    @Override
    public String getTitulo() {
        return "Reportes";
    }

    /** Habilita solo los campos que necesita el reporte elegido. */
    private void aplicarCampos() {
        ReporteHotel r = (ReporteHotel) cmbReporte.getSelectedItem();
        ReporteHotel.Parametro p = r.getParametro();
        txtDesde.setEnabled(p == ReporteHotel.Parametro.RANGO || p == ReporteHotel.Parametro.DIA);
        txtHasta.setEnabled(p == ReporteHotel.Parametro.RANGO);
        txtReserva.setEnabled(p == ReporteHotel.Parametro.RESERVA);
        switch (p) {
            case RANGO -> mostrar("Escriba las dos fechas del rango y clic en Generar PDF.");
            case DIA -> mostrar("Escriba el día en el campo 'desde / día' y clic en Generar PDF.");
            case RESERVA -> mostrar("Escriba el ID de la reserva y clic en Generar PDF.");
            default -> mostrar("Este reporte no pide datos. Clic en Generar PDF.");
        }
    }

    private void generar() {
        ReporteHotel r = (ReporteHotel) cmbReporte.getSelectedItem();
        LocalDate desde = null;
        LocalDate hasta = null;
        String id = null;
        String sufijo = LocalDate.now().toString();
        switch (r.getParametro()) {
            case RANGO -> {
                desde = fecha(txtDesde.getText(), "desde");
                hasta = fecha(txtHasta.getText(), "hasta");
                if (hasta.isBefore(desde)) {
                    throw new IllegalArgumentException("La fecha 'hasta' no puede ser anterior a 'desde'.");
                }
                sufijo = desde + "_" + hasta;
            }
            case DIA -> {
                desde = fecha(txtDesde.getText(), "día");
                sufijo = desde.toString();
            }
            case RESERVA -> {
                id = txtReserva.getText().trim();
                if (id.isEmpty()) {
                    throw new IllegalArgumentException("Escriba el ID de la reserva (por ejemplo R000001).");
                }
                sufijo = id;
            }
            default -> {
            }
        }
        File pdf = GeneradorReportes.generar(r, desde, hasta, id,
                archivo(r.name().toLowerCase() + "_" + sufijo + ".pdf"));
        abrir(pdf);
    }

    private static File archivo(String nombre) {
        return new File(new File(System.getProperty("user.home"), "HotelReportes"), nombre);
    }

    private void abrir(File pdf) {
        mostrar("PDF generado: " + pdf.getAbsolutePath());
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf);
            }
        } catch (Exception e) {
            mostrar("PDF generado: " + pdf.getAbsolutePath()
                    + "\n(No se pudo abrir automáticamente: " + e.getMessage() + ")");
        }
    }
}
