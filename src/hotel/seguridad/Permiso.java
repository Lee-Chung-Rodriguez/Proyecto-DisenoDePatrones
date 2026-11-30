package hotel.seguridad;

/**
 * Permisos de la aplicación. El nombre de cada constante coincide con la columna permisos.codigo de MySQL;
 * los permisos de cada rol se leen de la base (tablas rol_permiso/permisos), no están fijos en el código.
 */
public enum Permiso {
    RESERVA_VER,
    RESERVA_CREAR,
    RESERVA_MODIFICAR,
    RESERVA_CANCELAR,
    CHECKIN_REGISTRAR,
    CHECKOUT_REGISTRAR,
    CLIENTE_VER,
    CLIENTE_GESTIONAR,
    HABITACION_VER,
    HABITACION_GESTIONAR,
    HABITACION_ESTADO,
    CATEGORIA_VER,
    CATEGORIA_GESTIONAR,
    PAQUETE_VER,
    PAQUETE_GESTIONAR,
    SERVICIO_VER,
    SERVICIO_ASIGNAR,
    SERVICIO_GESTIONAR,
    PAGO_VER,
    PAGO_REGISTRAR,
    CONFIG_VER,
    CONFIG_EDITAR,
    REPORTE_VER,
    USUARIO_VER,
    USUARIO_GESTIONAR
}
