package hotel.reportes;

/**
 * Catálogo de reportes del hotel. Cada reporte tiene su plantilla .jrxml en esta carpeta
 * y declara qué datos pide al usuario (un rango de fechas, un día, un ID de reserva o nada).
 */
public enum ReporteHotel {
    RESERVAS_FECHAS("Reservas por fecha de entrada", "reservas_fechas.jrxml", Parametro.RANGO),
    FACTURA("Factura de una reserva", "factura.jrxml", Parametro.RESERVA),
    LLEGADAS_DIA("Llegadas del día (check-in previsto)", "llegadas_dia.jrxml", Parametro.DIA),
    SALIDAS_DIA("Salidas del día (check-out previsto)", "salidas_dia.jrxml", Parametro.DIA),
    OCUPACION("Ocupación de habitaciones por rango", "ocupacion_habitaciones.jrxml", Parametro.RANGO),
    INGRESOS_PAGOS("Pagos aprobados por rango", "ingresos_pagos.jrxml", Parametro.RANGO),
    INGRESOS_MEDIO("Ingresos por medio de pago", "ingresos_por_medio.jrxml", Parametro.RANGO),
    SERVICIOS_EXTRA("Servicios extra vendidos", "servicios_extra.jrxml", Parametro.RANGO),
    CANCELACIONES("Reservas canceladas por rango", "cancelaciones.jrxml", Parametro.RANGO),
    ESTADO_HABITACIONES("Estado actual de habitaciones", "estado_habitaciones.jrxml", Parametro.NINGUNO);

    /** Qué dato necesita el reporte del usuario. */
    public enum Parametro { NINGUNO, RANGO, DIA, RESERVA }

    private final String titulo;
    private final String plantilla;
    private final Parametro parametro;

    ReporteHotel(String titulo, String plantilla, Parametro parametro) {
        this.titulo = titulo;
        this.plantilla = plantilla;
        this.parametro = parametro;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getPlantilla() {
        return plantilla;
    }

    public Parametro getParametro() {
        return parametro;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
