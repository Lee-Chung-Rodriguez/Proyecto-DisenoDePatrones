# Pruebas con MySQL real (PENDIENTES: no se ejecutaron en el entorno de desarrollo)

Preparación: ejecutar `sql/hotel_hospedaje.sql`, crear `config/hotel.properties`, abrir el sistema.
Marque cada fila con el resultado real. Las consultas de verificación están al final del script SQL.

| # | Prueba | Resultado esperado | Resultado obtenido |
|---|--------|--------------------|--------------------|
| 1 | Ejecutar el script completo dos veces | Sin errores; conteos: permisos 24, rol_permiso 49 | |
| 2 | Iniciar con MySQL apagado | Mensaje claro; Reintentar / Cerrar; no entra | |
| 3 | Login `admin` / `Admin2026!` | Entra; 7 pestañas | |
| 4 | Login con clave incorrecta | Rechazado; no revela si el usuario existe | |
| 5 | Login `consulta` | Solo lectura; botones de crear/cobrar deshabilitados | |
| 6 | `recepcion`: crear reserva C001, hab. 101 | ID `R000001`; aparece en la tabla con estado CONFIRMADA | |
| 7 | Crear otra reserva que cruce fechas en la misma habitación | Rechazada con mensaje | |
| 8 | Modificar la reserva (fechas/huéspedes) | Se actualiza; solo si está CONFIRMADA | |
| 9 | Check-in | Reserva EN_CURSO; habitación OCUPADA | |
| 10 | Contratar Desayuno y Spa a la reserva | Se guardan; el total del check-out los incluye | |
| 11 | Check-out con tarjeta `TOK-DEMO-0001` | Pago APROBADO, FINALIZADA, habitación LIBRE, factura `F001-0001` | |
| 12 | Check-out con token `RECHAZADA-1` | Pago RECHAZADO registrado; la reserva sigue EN_CURSO | |
| 13 | Cancelar una reserva CONFIRMADA | Estado CANCELADA (se conserva el historial) | |
| 14 | `admin`: crear habitación 401 (Suite) y actualizar su tarifa | Se guarda y se ve tras reiniciar | |
| 15 | `admin`: crear servicio, categoría y paquete | Persisten tras reiniciar | |
| 16 | `admin`: cambiar IGV en Configuración | Persiste; el total de reservas cambia | |
| 17 | `admin`: crear usuario y entrar con él; desactivarlo | Entra; luego se rechaza | |
| 18 | `admin`: intentar desactivarse o quitarse el rol ADMIN a sí mismo | Rechazado | |
| 19 | Saltarse la UI: como `consulta`, llamar `sp_Reserva_Crear` por SQL | Error de permiso desde MySQL | |
| 20 | Apagar MySQL con el sistema abierto y operar | Mensaje de error; sin cierres inesperados ni datos a medias | |
