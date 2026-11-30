package hotel.reportes;

import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

/**
 * Genera reportes PDF con JasperReports. Las plantillas .jrxml están en esta carpeta y se leen
 * como recurso; los datos salen de la misma base MySQL que usa el sistema (AccesoDB).
 */
public final class GeneradorReportes {

    private GeneradorReportes() {
    }

    /**
     * @param desde     inicio del rango, o el día, según el reporte
     * @param hasta     fin del rango (solo se usa en reportes de rango)
     * @param idReserva ID de reserva (solo se usa en la factura)
     */
    public static File generar(ReporteHotel reporte, LocalDate desde, LocalDate hasta, String idReserva, File destino) {
        Map<String, Object> parametros = new HashMap<>();
        switch (reporte.getParametro()) {
            case RANGO -> {
                parametros.put("FECHA_INI", Date.valueOf(desde));
                parametros.put("FECHA_FIN", Date.valueOf(hasta));
                parametros.put("RANGO", "Del " + desde + " al " + hasta);
            }
            case DIA -> {
                parametros.put("DIA", Date.valueOf(desde));
                parametros.put("RANGO", "Día " + desde);
            }
            case RESERVA -> {
                parametros.put("ID_RESERVA", idReserva);
                parametros.put("RANGO", "Reserva " + idReserva);
            }
            default -> parametros.put("RANGO", "Situación al " + LocalDate.now());
        }
        return generar(reporte.getPlantilla(), parametros, destino);
    }

    private static File generar(String plantilla, Map<String, Object> parametros, File destino) {
        InputStream in = GeneradorReportes.class.getResourceAsStream(plantilla);
        if (in == null) {
            throw new IllegalStateException("No se encontró la plantilla " + plantilla + " dentro del proyecto.");
        }
        try (InputStream entrada = in) {
            JasperReport reporte = JasperCompileManager.compileReport(entrada);
            try (Connection cn = AccesoDB.getConnection()) {
                JasperPrint impresion = JasperFillManager.fillReport(reporte, parametros, cn);
                if (impresion.getPages().isEmpty()) {
                    throw new IllegalStateException("No hay datos para este reporte con los criterios indicados.");
                }
                File carpeta = destino.getAbsoluteFile().getParentFile();
                if (carpeta != null) {
                    carpeta.mkdirs();
                }
                JasperExportManager.exportReportToPdfFile(impresion, destino.getAbsolutePath());
                return destino;
            }
        } catch (JRException | IOException | SQLException e) {
            throw new ErrorPersistencia("No se pudo generar el reporte " + plantilla + ": " + e.getMessage(), e);
        }
    }
}
