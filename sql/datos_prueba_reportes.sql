-- =============================================================================
-- DATOS DE PRUEBA PARA LOS REPORTES (al menos 50 filas por reporte)
-- Ejecutar DESPUÉS de sql/hotel_hospedaje.sql, sobre la base hotel_hospedaje.
-- Es repetible: usa INSERT IGNORE y comprobaciones NOT EXISTS, no borra nada y no toca los
-- datos que usted ya haya creado desde la aplicación. Ids propios: reservas R000101-R000455,
-- facturas F001-0101 a F001-0160, clientes C101-C160, habitaciones 101-610.
-- NO ejecutado aún contra MySQL real: al terminar revise la sección de verificación (final).
-- =============================================================================
USE hotel_hospedaje;
SET NAMES utf8mb4;

SET @u   := COALESCE((SELECT id_usuario FROM usuarios WHERE usuario = 'recepcion' LIMIT 1),
                     (SELECT MIN(id_usuario) FROM usuarios));
SET @igv := COALESCE((SELECT CAST(valor AS DECIMAL(5,3)) FROM configuracion WHERE clave = 'tasa_igv'), 0.18);

START TRANSACTION;

-- Tabla auxiliar de números 1..100 (temporal: desaparece al cerrar la conexión)
DROP TEMPORARY TABLE IF EXISTS tmp_num;
CREATE TEMPORARY TABLE tmp_num (n INT NOT NULL PRIMARY KEY);
INSERT INTO tmp_num (n)
SELECT a.d + 10 * b.d + 1
FROM (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
      UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
CROSS JOIN
     (SELECT 0 AS d UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
      UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b;

-- -----------------------------------------------------------------------------
-- 1. HABITACIONES: 60 en total (pisos 1 a 6, 10 por piso). Las 6 originales se conservan.
--    Posiciones 1-4 Simple, 5-7 Familiar, 8-10 Suite (valores tomados de tipos_habitacion).
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO habitaciones (codigo, id_tipo, piso, capacidad, precio_base)
SELECT CAST(((t.n - 1) DIV 10 + 1) * 100 + MOD(t.n - 1, 10) + 1 AS CHAR),
       ti.id_tipo, (t.n - 1) DIV 10 + 1, ti.capacidad, ti.precio_base
FROM tmp_num t
JOIN tipos_habitacion ti
  ON ti.nombre = ELT(CASE WHEN MOD(t.n - 1, 10) < 4 THEN 1 WHEN MOD(t.n - 1, 10) < 7 THEN 2 ELSE 3 END,
                     'Simple', 'Familiar', 'Suite')
WHERE t.n <= 60;

-- -----------------------------------------------------------------------------
-- 2. CLIENTES: 60 (cada sexto es corporativo)
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO clientes (id_cliente, nombre, corporativo)
SELECT CONCAT('C', 100 + t.n),
       IF(MOD(t.n, 6) = 0,
          CONCAT('Corporación ',
                 ELT(MOD(t.n - 1, 15) + 1, 'Torres', 'Ramos', 'Díaz', 'Pérez', 'Quispe', 'Flores', 'Rojas',
                     'Mendoza', 'Castillo', 'Vargas', 'Herrera', 'Salazar', 'Paredes', 'Gutiérrez', 'Chávez'),
                 ' ', LPAD(t.n, 2, '0')),
          CONCAT(ELT(MOD(t.n - 1, 12) + 1, 'Ana', 'Luis', 'Carla', 'Jorge', 'María', 'Pedro', 'Lucía', 'Diego',
                     'Rosa', 'Miguel', 'Valeria', 'Andrés'),
                 ' ',
                 ELT(MOD(t.n - 1, 15) + 1, 'Torres', 'Ramos', 'Díaz', 'Pérez', 'Quispe', 'Flores', 'Rojas',
                     'Mendoza', 'Castillo', 'Vargas', 'Herrera', 'Salazar', 'Paredes', 'Gutiérrez', 'Chávez'))),
       IF(MOD(t.n, 6) = 0, 1, 0)
FROM tmp_num t
WHERE t.n <= 60;

-- -----------------------------------------------------------------------------
-- 3. RESERVAS
--    a) 60 FINALIZADAS en noviembre 2026 (una por habitación, 2 a 4 noches, terminan antes del 29/11)
--    b) 55 CANCELADAS con entrada en noviembre 2026
--    c) 5 EN_CURSO (28/11 al 02/12) en las habitaciones 606 a 610
--    d) 55 CONFIRMADAS que llegan el 01/12/2026 y salen el 03/12/2026 (una por habitación 1 a 55)
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO reservas (id_reserva, id_cliente, codigo_habitacion, fecha_entrada, fecha_salida,
                             num_huespedes, solicitud_especial, estado, id_usuario, creado_en)
SELECT CONCAT('R', LPAD(100 + e.n, 6, '0')),
       CONCAT('C', 101 + MOD(e.n * 7, 60)),
       h.codigo, e.fe, e.fe + INTERVAL (2 + MOD(e.n, 3)) DAY,
       1 + MOD(e.n, h.capacidad),
       ELT(MOD(e.n, 5) + 1, 'Sin requerimientos', 'Cama adicional', 'Piso alto', 'Llegada tardía', 'Cuna para bebé'),
       'FINALIZADA', @u, TIMESTAMP(e.fe - INTERVAL 5 DAY, '10:00:00')
FROM (SELECT t.n, DATE '2026-11-01' + INTERVAL MOD(t.n - 1, 24) DAY AS fe FROM tmp_num t WHERE t.n <= 60) e
JOIN habitaciones h
  ON CAST(h.codigo AS UNSIGNED) = ((e.n - 1) DIV 10 + 1) * 100 + MOD(e.n - 1, 10) + 1;

INSERT IGNORE INTO reservas (id_reserva, id_cliente, codigo_habitacion, fecha_entrada, fecha_salida,
                             num_huespedes, solicitud_especial, estado, id_usuario, creado_en)
SELECT CONCAT('R', LPAD(200 + e.n, 6, '0')),
       CONCAT('C', 101 + MOD(e.n * 11, 60)),
       h.codigo, e.fe, e.fe + INTERVAL (1 + MOD(e.n, 4)) DAY,
       1 + MOD(e.n, h.capacidad),
       '', 'CANCELADA', @u, TIMESTAMP(e.fe - INTERVAL 7 DAY, '09:00:00')
FROM (SELECT t.n, DATE '2026-11-02' + INTERVAL MOD(t.n * 5, 26) DAY AS fe,
             MOD(t.n * 7, 60) + 1 AS idx
      FROM tmp_num t WHERE t.n <= 55) e
JOIN habitaciones h
  ON CAST(h.codigo AS UNSIGNED) = ((e.idx - 1) DIV 10 + 1) * 100 + MOD(e.idx - 1, 10) + 1;

INSERT IGNORE INTO reservas (id_reserva, id_cliente, codigo_habitacion, fecha_entrada, fecha_salida,
                             num_huespedes, solicitud_especial, estado, id_usuario, creado_en)
SELECT CONCAT('R', LPAD(300 + e.n, 6, '0')),
       CONCAT('C', 101 + MOD(e.n * 13, 60)),
       h.codigo, DATE '2026-11-28', DATE '2026-12-02',
       1 + MOD(e.n, h.capacidad),
       'Sin requerimientos', 'EN_CURSO', @u, TIMESTAMP('2026-11-20', '10:00:00')
FROM (SELECT t.n, 55 + t.n AS idx FROM tmp_num t WHERE t.n <= 5) e
JOIN habitaciones h
  ON CAST(h.codigo AS UNSIGNED) = ((e.idx - 1) DIV 10 + 1) * 100 + MOD(e.idx - 1, 10) + 1;

INSERT IGNORE INTO reservas (id_reserva, id_cliente, codigo_habitacion, fecha_entrada, fecha_salida,
                             num_huespedes, solicitud_especial, estado, id_usuario, creado_en)
SELECT CONCAT('R', LPAD(400 + e.n, 6, '0')),
       CONCAT('C', 101 + MOD(e.n * 17, 60)),
       h.codigo, DATE '2026-12-01', DATE '2026-12-03',
       1 + MOD(e.n, h.capacidad),
       ELT(MOD(e.n, 5) + 1, 'Sin requerimientos', 'Cama adicional', 'Piso alto', 'Llegada tardía', 'Cuna para bebé'),
       'CONFIRMADA', @u, TIMESTAMP(DATE '2026-11-15' + INTERVAL MOD(e.n, 10) DAY, '10:00:00')
FROM (SELECT t.n, t.n AS idx FROM tmp_num t WHERE t.n <= 55) e
JOIN habitaciones h
  ON CAST(h.codigo AS UNSIGNED) = ((e.idx - 1) DIV 10 + 1) * 100 + MOD(e.idx - 1, 10) + 1;

-- -----------------------------------------------------------------------------
-- 4. SERVICIOS EXTRA contratados (2 o 3 por reserva) en las reservas finalizadas y en curso
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO reserva_servicio (id_reserva, id_servicio, precio_aplicado)
SELECT r.id_reserva, s.id_servicio, s.precio
FROM reservas r
JOIN servicios s
  ON s.activo = 1
 AND MOD(CAST(SUBSTRING(r.id_reserva, 2) AS UNSIGNED) + s.id_servicio, 3) <> 0
WHERE (r.id_reserva BETWEEN 'R000101' AND 'R000160' AND r.estado = 'FINALIZADA')
   OR (r.id_reserva BETWEEN 'R000301' AND 'R000305');

-- -----------------------------------------------------------------------------
-- 5. FACTURAS (una por reserva finalizada): subtotal = noches x tarifa + servicios; IGV de configuracion
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO facturas (numero, id_reserva, subtotal, igv, total, emitida_en)
SELECT CONCAT('F001-', LPAD(CAST(SUBSTRING(x.id_reserva, 2) AS UNSIGNED), 4, '0')),
       x.id_reserva,
       x.subtotal,
       ROUND(x.subtotal * @igv, 2),
       x.subtotal + ROUND(x.subtotal * @igv, 2),
       TIMESTAMP(x.fecha_salida, '11:30:00')
FROM (SELECT r.id_reserva, r.fecha_salida,
             DATEDIFF(r.fecha_salida, r.fecha_entrada) * h.precio_base
             + COALESCE((SELECT SUM(rs.precio_aplicado) FROM reserva_servicio rs
                         WHERE rs.id_reserva = r.id_reserva), 0) AS subtotal
      FROM reservas r
      JOIN habitaciones h ON h.codigo = r.codigo_habitacion
      WHERE r.estado = 'FINALIZADA' AND r.id_reserva BETWEEN 'R000101' AND 'R000160') x;

-- -----------------------------------------------------------------------------
-- 6. PAGOS: 60 aprobados (TARJETA y BILLETERA alternados) y 12 rechazados que no deben sumar en los reportes
-- -----------------------------------------------------------------------------
INSERT INTO pagos (id_reserva, monto, medio, estado, codigo_operacion, mensaje, id_usuario, fecha_pago)
SELECT r.id_reserva, f.total,
       IF(MOD(CAST(SUBSTRING(r.id_reserva, 2) AS UNSIGNED), 2) = 0, 'TARJETA', 'BILLETERA'),
       'APROBADO', CONCAT('TXN-', SUBSTRING(r.id_reserva, 2)), 'Pago aprobado', @u,
       TIMESTAMP(r.fecha_salida, '11:30:00')
FROM reservas r
JOIN facturas f ON f.id_reserva = r.id_reserva
WHERE r.estado = 'FINALIZADA' AND r.id_reserva BETWEEN 'R000101' AND 'R000160'
  AND NOT EXISTS (SELECT 1 FROM pagos p
                  WHERE p.id_reserva = r.id_reserva
                    AND p.codigo_operacion = CONCAT('TXN-', SUBSTRING(r.id_reserva, 2)));

INSERT INTO pagos (id_reserva, monto, medio, estado, codigo_operacion, mensaje, id_usuario, fecha_pago)
SELECT r.id_reserva, f.total, 'TARJETA', 'RECHAZADO',
       CONCAT('RECH-', SUBSTRING(r.id_reserva, 2)), 'Tarjeta rechazada por el emisor', @u,
       TIMESTAMP(r.fecha_salida, '11:15:00')
FROM reservas r
JOIN facturas f ON f.id_reserva = r.id_reserva
WHERE r.estado = 'FINALIZADA' AND r.id_reserva BETWEEN 'R000101' AND 'R000160'
  AND MOD(CAST(SUBSTRING(r.id_reserva, 2) AS UNSIGNED), 5) = 0
  AND NOT EXISTS (SELECT 1 FROM pagos p
                  WHERE p.id_reserva = r.id_reserva
                    AND p.codigo_operacion = CONCAT('RECH-', SUBSTRING(r.id_reserva, 2)));

-- -----------------------------------------------------------------------------
-- 7. ESTADO DE HABITACIONES coherente con las reservas (solo cambia las que están LIBRE)
-- -----------------------------------------------------------------------------
UPDATE habitaciones SET estado = 'OCUPADA'       WHERE codigo IN ('606','607','608','609','610') AND estado = 'LIBRE';
UPDATE habitaciones SET estado = 'MANTENIMIENTO' WHERE codigo IN ('107','209','401','503')       AND estado = 'LIBRE';
UPDATE habitaciones SET estado = 'LIMPIEZA'      WHERE codigo IN ('103','202','305','408','507','602') AND estado = 'LIBRE';

-- -----------------------------------------------------------------------------
-- 8. CORRELATIVOS: la próxima reserva creada desde la aplicación será R000456 y la próxima factura F001-0161
-- -----------------------------------------------------------------------------
UPDATE control SET valor = GREATEST(valor, 455) WHERE parametro = 'RESERVA';
UPDATE control SET valor = GREATEST(valor, 160) WHERE parametro = 'FACTURA';

COMMIT;
DROP TEMPORARY TABLE IF EXISTS tmp_num;

-- =============================================================================
-- VERIFICACIÓN: cada fila usa el mismo filtro que su reporte. Esperado en la columna filas: 50 o más.
-- (Los valores exactos suponen que la base no tenía habitaciones ni reservas extra de pruebas anteriores.)
-- =============================================================================
SELECT '21 Reservas por fecha (2026-11-01 a 2026-11-30)' AS reporte, COUNT(*) AS filas
FROM reservas WHERE fecha_entrada BETWEEN '2026-11-01' AND '2026-11-30'                                   -- (120)
UNION ALL SELECT '22 Facturas disponibles (R000101 a R000160)', COUNT(*)
FROM facturas WHERE id_reserva BETWEEN 'R000101' AND 'R000160'                                            -- (60)
UNION ALL SELECT '23a Llegadas del día 2026-12-01', COUNT(*)
FROM reservas WHERE fecha_entrada = '2026-12-01' AND estado IN ('CONFIRMADA','EN_CURSO')                  -- (55)
UNION ALL SELECT '23b Salidas del día 2026-12-03', COUNT(*)
FROM reservas WHERE fecha_salida = '2026-12-03' AND estado IN ('CONFIRMADA','EN_CURSO')                   -- (55)
UNION ALL SELECT '24 Ocupación (2026-11-01 a 2026-11-30)', COUNT(*)
FROM habitaciones h
LEFT JOIN reservas r ON r.codigo_habitacion = h.codigo AND r.estado <> 'CANCELADA'
     AND r.fecha_entrada <= '2026-11-30' AND r.fecha_salida > '2026-11-01'                                -- (65)
UNION ALL SELECT '25a Pagos aprobados (noviembre)', COUNT(*)
FROM pagos WHERE estado = 'APROBADO' AND DATE(fecha_pago) BETWEEN '2026-11-01' AND '2026-11-30'           -- (60)
UNION ALL SELECT '25b Pagos aprobados agrupados por medio (2 filas, suman 50+ pagos)', COUNT(*)
FROM (SELECT medio FROM pagos WHERE estado = 'APROBADO'
        AND DATE(fecha_pago) BETWEEN '2026-11-01' AND '2026-11-30' GROUP BY medio) m                      -- (2)
UNION ALL SELECT '26 Servicios extra vendidos (noviembre)', COUNT(*)
FROM reserva_servicio rs JOIN reservas r ON r.id_reserva = rs.id_reserva
WHERE r.fecha_entrada BETWEEN '2026-11-01' AND '2026-11-30' AND r.estado <> 'CANCELADA'                   -- (130 a 195)
UNION ALL SELECT '27 Reservas canceladas (noviembre)', COUNT(*)
FROM reservas WHERE estado = 'CANCELADA' AND fecha_entrada BETWEEN '2026-11-01' AND '2026-11-30'          -- (55)
UNION ALL SELECT '28 Estado de habitaciones', COUNT(*)
FROM habitaciones;                                                                                        -- (60)
