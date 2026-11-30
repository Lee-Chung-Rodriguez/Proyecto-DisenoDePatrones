-- =============================================================================
-- SISTEMA DE GESTIÓN DE HOSPEDAJE PARA UN HOTEL  ·  Base de datos MySQL 8.0.16+
-- Script completo e idempotente: se ejecuta en MySQL Workbench sobre una instalación nueva
-- (File > Open SQL Script > Ctrl+Shift+Enter). Cuentas y claves de prueba al final del archivo.
--
-- IMPORTANTE: si ya había ejecutado una versión anterior de este script (esquema antiguo con
-- tablas "control/usuarios/clientes/habitaciones/reservas" sin roles), descomente la línea
-- DROP DATABASE de abajo UNA vez para recrear el esquema; "IF NOT EXISTS" no modifica tablas viejas.
-- =============================================================================

-- DROP DATABASE IF EXISTS hotel_hospedaje;

CREATE DATABASE IF NOT EXISTS hotel_hospedaje
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hotel_hospedaje;
SET NAMES utf8mb4;

-- =============================================================================
-- 1. SEGURIDAD: roles, permisos y usuarios
-- =============================================================================
CREATE TABLE IF NOT EXISTS roles (
    id_rol      INT          NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(20)  NOT NULL,
    descripcion VARCHAR(150) NOT NULL,
    PRIMARY KEY (id_rol),
    UNIQUE KEY uq_roles_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS permisos (
    id_permiso  INT          NOT NULL AUTO_INCREMENT,
    codigo      VARCHAR(40)  NOT NULL,
    descripcion VARCHAR(150) NOT NULL,
    PRIMARY KEY (id_permiso),
    UNIQUE KEY uq_permisos_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rol_permiso (
    id_rol     INT NOT NULL,
    id_permiso INT NOT NULL,
    PRIMARY KEY (id_rol, id_permiso),
    CONSTRAINT fk_rp_rol     FOREIGN KEY (id_rol)     REFERENCES roles (id_rol)       ON DELETE CASCADE,
    CONSTRAINT fk_rp_permiso FOREIGN KEY (id_permiso) REFERENCES permisos (id_permiso) ON DELETE CASCADE
) ENGINE=InnoDB;

-- clave_hash: PBKDF2-HMAC-SHA256 con sal por usuario (formato pbkdf2_sha256$iteraciones$sal$hash).
-- La verificación se hace en Java (hotel.seguridad.ClaveHash); nunca se guarda texto plano.
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario    INT          NOT NULL AUTO_INCREMENT,
    usuario       VARCHAR(50)  NOT NULL,
    nombre        VARCHAR(100) NOT NULL,
    clave_hash    VARCHAR(255) NOT NULL,
    id_rol        INT          NOT NULL,
    activo        TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso TIMESTAMP    NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuarios_usuario (usuario),
    KEY ix_usuarios_rol (id_rol),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol) REFERENCES roles (id_rol),
    CONSTRAINT ck_usuarios_usuario CHECK (CHAR_LENGTH(TRIM(usuario)) >= 3)
) ENGINE=InnoDB;

-- =============================================================================
-- 2. CONFIGURACIÓN Y CORRELATIVOS
-- =============================================================================
-- Valores que lee el Singleton ConfiguracionHotel.
CREATE TABLE IF NOT EXISTS configuracion (
    clave VARCHAR(40)  NOT NULL,
    valor VARCHAR(100) NOT NULL,
    PRIMARY KEY (clave)
) ENGINE=InnoDB;

-- Contadores atómicos (ids de reserva y número de factura).
CREATE TABLE IF NOT EXISTS control (
    parametro VARCHAR(30) NOT NULL,
    valor     INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (parametro)
) ENGINE=InnoDB;

-- =============================================================================
-- 3. CATÁLOGOS: tipos de habitación, categorías, servicios, paquetes
-- =============================================================================
-- Valores por defecto de cada clase de habitación (Factory Method: Simple, Familiar, Suite).
CREATE TABLE IF NOT EXISTS tipos_habitacion (
    id_tipo     INT           NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(30)   NOT NULL,
    capacidad   INT           NOT NULL,
    precio_base DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_tipo),
    UNIQUE KEY uq_tipos_nombre (nombre),
    CONSTRAINT ck_tipos_capacidad CHECK (capacidad >= 1),
    CONSTRAINT ck_tipos_precio    CHECK (precio_base > 0)
) ENGINE=InnoDB;

-- Categorías de hospedaje (Abstract Factory): tipo de habitación + kit de amenidades + política de cancelación.
CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(40)  NOT NULL,
    descripcion  VARCHAR(150) NOT NULL DEFAULT '',
    id_tipo      INT          NOT NULL,
    kit          ENUM('BASICO','FAMILIAR','PREMIUM')                 NOT NULL,
    politica     ENUM('NO_REEMBOLSABLE','PARCIAL','FLEXIBLE')        NOT NULL,
    PRIMARY KEY (id_categoria),
    UNIQUE KEY uq_categorias_nombre (nombre),
    KEY ix_categorias_tipo (id_tipo),
    CONSTRAINT fk_categorias_tipo FOREIGN KEY (id_tipo) REFERENCES tipos_habitacion (id_tipo)
) ENGINE=InnoDB;

-- Servicios extra (Decorator): el precio vive aquí y no en el código.
CREATE TABLE IF NOT EXISTS servicios (
    id_servicio INT           NOT NULL AUTO_INCREMENT,
    codigo      VARCHAR(20)   NOT NULL,
    nombre      VARCHAR(50)   NOT NULL,
    precio      DECIMAL(10,2) NOT NULL,
    activo      TINYINT(1)    NOT NULL DEFAULT 1,
    PRIMARY KEY (id_servicio),
    UNIQUE KEY uq_servicios_codigo (codigo),
    UNIQUE KEY uq_servicios_nombre (nombre),
    CONSTRAINT ck_servicios_precio CHECK (precio >= 0)
) ENGINE=InnoDB;

-- Plantillas de paquetes (Prototype). descuento es una fracción: 0.10 = 10 %.
CREATE TABLE IF NOT EXISTS paquetes (
    clave     VARCHAR(30)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    id_tipo   INT          NOT NULL,
    noches    INT          NOT NULL,
    descuento DECIMAL(4,3) NOT NULL DEFAULT 0,
    PRIMARY KEY (clave),
    KEY ix_paquetes_tipo (id_tipo),
    CONSTRAINT fk_paquetes_tipo FOREIGN KEY (id_tipo) REFERENCES tipos_habitacion (id_tipo),
    CONSTRAINT ck_paquetes_noches    CHECK (noches >= 1),
    CONSTRAINT ck_paquetes_descuento CHECK (descuento BETWEEN 0 AND 1)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS paquete_servicio (
    clave       VARCHAR(30) NOT NULL,
    id_servicio INT         NOT NULL,
    PRIMARY KEY (clave, id_servicio),
    CONSTRAINT fk_ps_paquete  FOREIGN KEY (clave)       REFERENCES paquetes (clave)       ON DELETE CASCADE,
    CONSTRAINT fk_ps_servicio FOREIGN KEY (id_servicio) REFERENCES servicios (id_servicio)
) ENGINE=InnoDB;

-- =============================================================================
-- 4. OPERACIÓN: clientes, habitaciones, reservas, servicios contratados, pagos, facturas
-- =============================================================================
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente  VARCHAR(20)  NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    corporativo TINYINT(1)   NOT NULL DEFAULT 0,
    PRIMARY KEY (id_cliente),
    CONSTRAINT ck_clientes_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) >= 1)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS habitaciones (
    codigo      VARCHAR(10)   NOT NULL,
    id_tipo     INT           NOT NULL,
    piso        INT           NOT NULL,
    capacidad   INT           NOT NULL,
    precio_base DECIMAL(10,2) NOT NULL,
    estado      ENUM('LIBRE','OCUPADA','LIMPIEZA','MANTENIMIENTO') NOT NULL DEFAULT 'LIBRE',
    PRIMARY KEY (codigo),
    KEY ix_habitaciones_tipo (id_tipo),
    KEY ix_habitaciones_estado (estado),
    CONSTRAINT fk_habitaciones_tipo FOREIGN KEY (id_tipo) REFERENCES tipos_habitacion (id_tipo),
    CONSTRAINT ck_hab_piso      CHECK (piso >= 1),
    CONSTRAINT ck_hab_capacidad CHECK (capacidad >= 1),
    CONSTRAINT ck_hab_precio    CHECK (precio_base > 0)
) ENGINE=InnoDB;

-- idreserva lo genera sp_Reserva_Crear (R000001, R000002, ...).
CREATE TABLE IF NOT EXISTS reservas (
    id_reserva        VARCHAR(20)  NOT NULL,
    id_cliente        VARCHAR(20)  NOT NULL,
    codigo_habitacion VARCHAR(10)  NOT NULL,
    fecha_entrada     DATE         NOT NULL,
    fecha_salida      DATE         NOT NULL,
    num_huespedes     INT          NOT NULL,
    solicitud_especial VARCHAR(255) NOT NULL DEFAULT '',
    estado            ENUM('CONFIRMADA','EN_CURSO','FINALIZADA','CANCELADA') NOT NULL DEFAULT 'CONFIRMADA',
    id_usuario        INT          NOT NULL,
    creado_en         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_reserva),
    KEY ix_reservas_cliente (id_cliente),
    KEY ix_reservas_usuario (id_usuario),
    KEY ix_reservas_estado (estado),
    KEY ix_reservas_disponibilidad (codigo_habitacion, fecha_entrada, fecha_salida),
    CONSTRAINT fk_reservas_cliente    FOREIGN KEY (id_cliente)        REFERENCES clientes (id_cliente),
    CONSTRAINT fk_reservas_habitacion FOREIGN KEY (codigo_habitacion) REFERENCES habitaciones (codigo),
    CONSTRAINT fk_reservas_usuario    FOREIGN KEY (id_usuario)        REFERENCES usuarios (id_usuario),
    CONSTRAINT ck_reservas_fechas     CHECK (fecha_salida > fecha_entrada),
    CONSTRAINT ck_reservas_huespedes  CHECK (num_huespedes >= 1)
) ENGINE=InnoDB;

-- Servicios extra contratados sobre una reserva (precio congelado al contratar).
CREATE TABLE IF NOT EXISTS reserva_servicio (
    id_reserva     VARCHAR(20)   NOT NULL,
    id_servicio    INT           NOT NULL,
    precio_aplicado DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_reserva, id_servicio),
    CONSTRAINT fk_rs_reserva  FOREIGN KEY (id_reserva)  REFERENCES reservas (id_reserva) ON DELETE CASCADE,
    CONSTRAINT fk_rs_servicio FOREIGN KEY (id_servicio) REFERENCES servicios (id_servicio)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
    id_pago         BIGINT        NOT NULL AUTO_INCREMENT,
    id_reserva      VARCHAR(20)   NOT NULL,
    monto           DECIMAL(10,2) NOT NULL,
    medio           ENUM('TARJETA','BILLETERA') NOT NULL,
    estado          ENUM('APROBADO','RECHAZADO') NOT NULL,
    codigo_operacion VARCHAR(60)  NOT NULL DEFAULT '',
    mensaje         VARCHAR(255)  NOT NULL DEFAULT '',
    id_usuario      INT           NOT NULL,
    fecha_pago      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pago),
    KEY ix_pagos_reserva (id_reserva),
    KEY ix_pagos_usuario (id_usuario),
    CONSTRAINT fk_pagos_reserva FOREIGN KEY (id_reserva) REFERENCES reservas (id_reserva),
    CONSTRAINT fk_pagos_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario),
    CONSTRAINT ck_pagos_monto CHECK (monto > 0)
) ENGINE=InnoDB;

-- Una factura por reserva, emitida al hacer check-out (Caja).
CREATE TABLE IF NOT EXISTS facturas (
    id_factura  BIGINT        NOT NULL AUTO_INCREMENT,
    numero      VARCHAR(20)   NOT NULL,
    id_reserva  VARCHAR(20)   NOT NULL,
    subtotal    DECIMAL(10,2) NOT NULL,
    igv         DECIMAL(10,2) NOT NULL,
    total       DECIMAL(10,2) NOT NULL,
    emitida_en  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_factura),
    UNIQUE KEY uq_facturas_numero (numero),
    UNIQUE KEY uq_facturas_reserva (id_reserva),
    CONSTRAINT fk_facturas_reserva FOREIGN KEY (id_reserva) REFERENCES reservas (id_reserva),
    CONSTRAINT ck_facturas_montos CHECK (subtotal >= 0 AND igv >= 0 AND total >= subtotal)
) ENGINE=InnoDB;

-- =============================================================================
-- 5. DATOS INICIALES
-- =============================================================================
INSERT IGNORE INTO roles (nombre, descripcion) VALUES
('ADMIN',     'Administrador: acceso total, incluida la gestión de usuarios y la configuración'),
('RECEPCION', 'Recepcionista: reservas, check-in/check-out, estados de habitación y cobros'),
('CONSULTA',  'Personal de consulta: solo lectura en todos los módulos');

INSERT IGNORE INTO permisos (codigo, descripcion) VALUES
('RESERVA_VER',          'Consultar reservas'),
('RESERVA_CREAR',        'Registrar reservas'),
('RESERVA_MODIFICAR',    'Modificar reservas'),
('RESERVA_CANCELAR',     'Cancelar reservas'),
('CHECKIN_REGISTRAR',    'Registrar check-in'),
('CHECKOUT_REGISTRAR',   'Registrar check-out y emitir factura'),
('CLIENTE_VER',          'Consultar clientes'),
('CLIENTE_GESTIONAR',    'Registrar y modificar clientes'),
('HABITACION_VER',       'Consultar habitaciones'),
('HABITACION_GESTIONAR', 'Crear, modificar y eliminar habitaciones'),
('HABITACION_ESTADO',    'Cambiar el estado de una habitación'),
('CATEGORIA_VER',        'Consultar categorías'),
('CATEGORIA_GESTIONAR',  'Crear, modificar y eliminar categorías'),
('PAQUETE_VER',          'Consultar paquetes'),
('PAQUETE_GESTIONAR',    'Crear, modificar y eliminar paquetes'),
('SERVICIO_VER',         'Consultar servicios y su costo'),
('SERVICIO_ASIGNAR',     'Contratar servicios extra sobre una reserva'),
('SERVICIO_GESTIONAR',   'Crear, modificar y eliminar servicios y precios'),
('PAGO_VER',             'Consultar pagos y facturas'),
('PAGO_REGISTRAR',       'Registrar cobros'),
('CONFIG_VER',           'Consultar la configuración del hotel'),
('CONFIG_EDITAR',        'Modificar la configuración del hotel'),
('REPORTE_VER',          'Generar reportes en PDF'),
('USUARIO_VER',          'Consultar usuarios'),
('USUARIO_GESTIONAR',    'Crear, modificar, desactivar usuarios y cambiar roles');

-- ADMIN: todos los permisos.
INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso FROM roles r CROSS JOIN permisos p WHERE r.nombre = 'ADMIN';

-- RECEPCION: operación diaria; no gestiona catálogos, configuración ni usuarios.
INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso FROM roles r JOIN permisos p ON p.codigo IN (
    'RESERVA_VER','RESERVA_CREAR','RESERVA_MODIFICAR','RESERVA_CANCELAR',
    'CHECKIN_REGISTRAR','CHECKOUT_REGISTRAR','CLIENTE_VER','CLIENTE_GESTIONAR',
    'HABITACION_VER','HABITACION_ESTADO','CATEGORIA_VER','PAQUETE_VER',
    'SERVICIO_VER','SERVICIO_ASIGNAR','PAGO_VER','PAGO_REGISTRAR','CONFIG_VER','REPORTE_VER')
WHERE r.nombre = 'RECEPCION';

-- CONSULTA: solo permisos *_VER.
INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso FROM roles r JOIN permisos p ON p.codigo LIKE '%\_VER'
WHERE r.nombre = 'CONSULTA';

-- Claves de EJEMPLO (cámbielas antes de cualquier uso real): Admin2026! / Recepcion2026! / Consulta2026!
INSERT IGNORE INTO usuarios (usuario, nombre, clave_hash, id_rol)
SELECT 'admin', 'Administrador del Hotel',
       'pbkdf2_sha256$210000$V1Y1kDF3sYpbCo4r9fQATQ==$N4mXl1xx05UGWNxz2R+/cqxinjWO4mk0BLp7m3TrhZ0=', id_rol
FROM roles WHERE nombre = 'ADMIN';
INSERT IGNORE INTO usuarios (usuario, nombre, clave_hash, id_rol)
SELECT 'recepcion', 'Recepcionista de Turno',
       'pbkdf2_sha256$210000$QVXZW/0Gd9I7rPgFJ0+pAg==$tkgJgNsSschonGd2BDy0o9hFti+G6kswCDqlf0Mmcp0=', id_rol
FROM roles WHERE nombre = 'RECEPCION';
INSERT IGNORE INTO usuarios (usuario, nombre, clave_hash, id_rol)
SELECT 'consulta', 'Personal de Consulta',
       'pbkdf2_sha256$210000$6jniTFU5GZoxSInk6VaWhw==$Ov6um9KRBeMxBhDMfaPIJNnIXf2EREJjWLM238nPAWE=', id_rol
FROM roles WHERE nombre = 'CONSULTA';

INSERT IGNORE INTO configuracion (clave, valor) VALUES
('nombre_hotel',   'Hotel Plaza Real'),
('moneda',         'PEN'),
('tasa_igv',       '0.18'),
('hora_checkin',   '14:00'),
('hora_checkout',  '12:00');

INSERT IGNORE INTO control (parametro, valor) VALUES ('RESERVA', 0), ('FACTURA', 0);

-- Los valores coinciden con las clases Java (HabitacionSimple, HabitacionFamiliar, Suite).
INSERT IGNORE INTO tipos_habitacion (nombre, capacidad, precio_base) VALUES
('Simple',   2, 120.00),
('Familiar', 5, 260.00),
('Suite',    3, 450.00);

INSERT IGNORE INTO categorias (nombre, descripcion, id_tipo, kit, politica)
SELECT 'Económica', 'Habitación simple con amenidades esenciales y tarifa sin reembolso',
       id_tipo, 'BASICO', 'NO_REEMBOLSABLE' FROM tipos_habitacion WHERE nombre = 'Simple';
INSERT IGNORE INTO categorias (nombre, descripcion, id_tipo, kit, politica)
SELECT 'Familiar', 'Habitación familiar con kit infantil y cancelación parcial',
       id_tipo, 'FAMILIAR', 'PARCIAL' FROM tipos_habitacion WHERE nombre = 'Familiar';
INSERT IGNORE INTO categorias (nombre, descripcion, id_tipo, kit, politica)
SELECT 'Premium', 'Suite con amenidades de lujo y cancelación flexible',
       id_tipo, 'PREMIUM', 'FLEXIBLE' FROM tipos_habitacion WHERE nombre = 'Suite';

INSERT IGNORE INTO servicios (codigo, nombre, precio) VALUES
('DESAYUNO',       'Desayuno',       30.00),
('SPA',            'Spa',           120.00),
('ESTACIONAMIENTO','Estacionamiento',40.00),
('LAVANDERIA',     'Lavandería',     35.00);

INSERT IGNORE INTO paquetes (clave, nombre, id_tipo, noches, descuento)
SELECT 'LUNA_DE_MIEL', 'Luna de miel', id_tipo, 3, 0.100 FROM tipos_habitacion WHERE nombre = 'Suite';
INSERT IGNORE INTO paquetes (clave, nombre, id_tipo, noches, descuento)
SELECT 'CORPORATIVO',  'Corporativo',  id_tipo, 2, 0.150 FROM tipos_habitacion WHERE nombre = 'Simple';
INSERT IGNORE INTO paquetes (clave, nombre, id_tipo, noches, descuento)
SELECT 'FAMILIAR',     'Familiar',     id_tipo, 4, 0.050 FROM tipos_habitacion WHERE nombre = 'Familiar';

INSERT IGNORE INTO paquete_servicio (clave, id_servicio)
SELECT 'LUNA_DE_MIEL', id_servicio FROM servicios WHERE codigo IN ('DESAYUNO','SPA');
INSERT IGNORE INTO paquete_servicio (clave, id_servicio)
SELECT 'CORPORATIVO',  id_servicio FROM servicios WHERE codigo IN ('DESAYUNO','ESTACIONAMIENTO');
INSERT IGNORE INTO paquete_servicio (clave, id_servicio)
SELECT 'FAMILIAR',     id_servicio FROM servicios WHERE codigo IN ('DESAYUNO','LAVANDERIA');

INSERT IGNORE INTO habitaciones (codigo, id_tipo, piso, capacidad, precio_base)
SELECT h.codigo, t.id_tipo, h.piso, t.capacidad, t.precio_base
FROM (SELECT '101' AS codigo, 'Simple' AS tipo, 1 AS piso UNION ALL
      SELECT '102', 'Simple',   1 UNION ALL
      SELECT '103', 'Familiar', 1 UNION ALL
      SELECT '201', 'Familiar', 2 UNION ALL
      SELECT '202', 'Suite',    2 UNION ALL
      SELECT '301', 'Suite',    3) h
JOIN tipos_habitacion t ON t.nombre = h.tipo;

INSERT IGNORE INTO clientes (id_cliente, nombre, corporativo) VALUES
('C001', 'Ana Torres', 0),
('C002', 'Corporación Horizonte', 1);

-- =============================================================================
-- 6. FUNCIONES Y PROCEDIMIENTOS ALMACENADOS
--    Los procedimientos que modifican datos verifican el permiso del usuario en la propia base
--    (fn_tiene_permiso), de modo que el control de acceso no depende solo de la interfaz.
-- =============================================================================
DELIMITER $$

DROP FUNCTION IF EXISTS fn_tiene_permiso$$
CREATE FUNCTION fn_tiene_permiso(p_id_usuario INT, p_codigo VARCHAR(40))
RETURNS TINYINT(1)
READS SQL DATA
BEGIN
    DECLARE v_total INT DEFAULT 0;
    SELECT COUNT(*) INTO v_total
    FROM usuarios u
    JOIN rol_permiso rp ON rp.id_rol = u.id_rol
    JOIN permisos p     ON p.id_permiso = rp.id_permiso
    WHERE u.id_usuario = p_id_usuario AND u.activo = 1 AND p.codigo = p_codigo;
    RETURN v_total > 0;
END$$

-- Correlativo atómico: LAST_INSERT_ID(expr) evita condiciones de carrera entre conexiones.
DROP PROCEDURE IF EXISTS sp_GenerarCorrelativo$$
CREATE PROCEDURE sp_GenerarCorrelativo(IN p_parametro VARCHAR(30), OUT p_valor INT)
BEGIN
    INSERT IGNORE INTO control (parametro, valor) VALUES (p_parametro, 0);
    UPDATE control SET valor = LAST_INSERT_ID(valor + 1) WHERE parametro = p_parametro;
    SET p_valor = LAST_INSERT_ID();
END$$

-- Login: devuelve el usuario con su hash; la contraseña se verifica en Java.
DROP PROCEDURE IF EXISTS sp_Usuario_Autenticar$$
CREATE PROCEDURE sp_Usuario_Autenticar(IN p_usuario VARCHAR(50))
BEGIN
    SELECT u.id_usuario, u.usuario, u.nombre, u.clave_hash, u.activo, r.nombre AS rol
    FROM usuarios u
    JOIN roles r ON r.id_rol = u.id_rol
    WHERE u.usuario = p_usuario;
END$$

DROP PROCEDURE IF EXISTS sp_Usuario_Permisos$$
CREATE PROCEDURE sp_Usuario_Permisos(IN p_id_usuario INT)
BEGIN
    SELECT p.codigo
    FROM usuarios u
    JOIN rol_permiso rp ON rp.id_rol = u.id_rol
    JOIN permisos p     ON p.id_permiso = rp.id_permiso
    WHERE u.id_usuario = p_id_usuario AND u.activo = 1
    ORDER BY p.codigo;
END$$

DROP PROCEDURE IF EXISTS sp_Usuario_RegistrarAcceso$$
CREATE PROCEDURE sp_Usuario_RegistrarAcceso(IN p_id_usuario INT)
BEGIN
    UPDATE usuarios SET ultimo_acceso = CURRENT_TIMESTAMP WHERE id_usuario = p_id_usuario;
END$$

-- Crea una reserva validando permiso, capacidad y disponibilidad (con la habitación bloqueada).
DROP PROCEDURE IF EXISTS sp_Reserva_Crear$$
CREATE PROCEDURE sp_Reserva_Crear(
    IN  p_id_usuario INT,
    IN  p_id_cliente VARCHAR(20),
    IN  p_codigo_habitacion VARCHAR(10),
    IN  p_entrada DATE,
    IN  p_salida DATE,
    IN  p_huespedes INT,
    IN  p_solicitud VARCHAR(255),
    OUT p_id_reserva VARCHAR(20))
BEGIN
    DECLARE v_capacidad INT DEFAULT NULL;
    DECLARE v_conflictos INT DEFAULT 0;
    DECLARE v_correlativo INT;

    IF fn_tiene_permiso(p_id_usuario, 'RESERVA_CREAR') = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permiso denegado: su perfil no puede registrar reservas.';
    END IF;
    IF p_entrada IS NULL OR p_salida IS NULL OR p_salida <= p_entrada THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de salida debe ser posterior a la de entrada.';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM clientes WHERE id_cliente = p_id_cliente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El cliente indicado no existe.';
    END IF;

    SELECT capacidad INTO v_capacidad FROM habitaciones WHERE codigo = p_codigo_habitacion FOR UPDATE;
    IF v_capacidad IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La habitación indicada no existe.';
    END IF;
    IF p_huespedes < 1 OR p_huespedes > v_capacidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El número de huéspedes excede la capacidad de la habitación.';
    END IF;

    SELECT COUNT(*) INTO v_conflictos
    FROM reservas
    WHERE codigo_habitacion = p_codigo_habitacion
      AND estado IN ('CONFIRMADA', 'EN_CURSO')
      AND fecha_entrada < p_salida AND fecha_salida > p_entrada;
    IF v_conflictos > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La habitación no está disponible en las fechas solicitadas.';
    END IF;

    CALL sp_GenerarCorrelativo('RESERVA', v_correlativo);
    SET p_id_reserva = CONCAT('R', LPAD(v_correlativo, 6, '0'));

    INSERT INTO reservas (id_reserva, id_cliente, codigo_habitacion, fecha_entrada, fecha_salida,
                          num_huespedes, solicitud_especial, estado, id_usuario)
    VALUES (p_id_reserva, p_id_cliente, p_codigo_habitacion, p_entrada, p_salida,
            p_huespedes, IFNULL(p_solicitud, ''), 'CONFIRMADA', p_id_usuario);
END$$

-- Modifica habitación, fechas, huéspedes o solicitud de una reserva aún CONFIRMADA.
DROP PROCEDURE IF EXISTS sp_Reserva_Modificar$$
CREATE PROCEDURE sp_Reserva_Modificar(
    IN p_id_usuario INT,
    IN p_id_reserva VARCHAR(20),
    IN p_codigo_habitacion VARCHAR(10),
    IN p_entrada DATE,
    IN p_salida DATE,
    IN p_huespedes INT,
    IN p_solicitud VARCHAR(255))
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;
    DECLARE v_capacidad INT DEFAULT NULL;
    DECLARE v_conflictos INT DEFAULT 0;

    IF fn_tiene_permiso(p_id_usuario, 'RESERVA_MODIFICAR') = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permiso denegado: su perfil no puede modificar reservas.';
    END IF;
    IF p_entrada IS NULL OR p_salida IS NULL OR p_salida <= p_entrada THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de salida debe ser posterior a la de entrada.';
    END IF;

    SELECT estado INTO v_estado FROM reservas WHERE id_reserva = p_id_reserva FOR UPDATE;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva indicada no existe.';
    END IF;
    IF v_estado <> 'CONFIRMADA' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden modificar reservas en estado CONFIRMADA.';
    END IF;

    SELECT capacidad INTO v_capacidad FROM habitaciones WHERE codigo = p_codigo_habitacion FOR UPDATE;
    IF v_capacidad IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La habitación indicada no existe.';
    END IF;
    IF p_huespedes < 1 OR p_huespedes > v_capacidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El número de huéspedes excede la capacidad de la habitación.';
    END IF;

    SELECT COUNT(*) INTO v_conflictos
    FROM reservas
    WHERE codigo_habitacion = p_codigo_habitacion
      AND id_reserva <> p_id_reserva
      AND estado IN ('CONFIRMADA', 'EN_CURSO')
      AND fecha_entrada < p_salida AND fecha_salida > p_entrada;
    IF v_conflictos > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La habitación no está disponible en las fechas solicitadas.';
    END IF;

    UPDATE reservas
    SET codigo_habitacion = p_codigo_habitacion, fecha_entrada = p_entrada, fecha_salida = p_salida,
        num_huespedes = p_huespedes, solicitud_especial = IFNULL(p_solicitud, '')
    WHERE id_reserva = p_id_reserva;
END$$

-- Cancela (no borra) una reserva CONFIRMADA; se conserva el historial y sus relaciones.
DROP PROCEDURE IF EXISTS sp_Reserva_Cancelar$$
CREATE PROCEDURE sp_Reserva_Cancelar(IN p_id_usuario INT, IN p_id_reserva VARCHAR(20))
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;

    IF fn_tiene_permiso(p_id_usuario, 'RESERVA_CANCELAR') = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permiso denegado: su perfil no puede cancelar reservas.';
    END IF;
    SELECT estado INTO v_estado FROM reservas WHERE id_reserva = p_id_reserva FOR UPDATE;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva indicada no existe.';
    END IF;
    IF v_estado <> 'CONFIRMADA' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden cancelar reservas en estado CONFIRMADA.';
    END IF;
    UPDATE reservas SET estado = 'CANCELADA' WHERE id_reserva = p_id_reserva;
END$$

-- Check-in: la reserva pasa a EN_CURSO y la habitación a OCUPADA (una sola unidad de trabajo).
DROP PROCEDURE IF EXISTS sp_Reserva_CheckIn$$
CREATE PROCEDURE sp_Reserva_CheckIn(IN p_id_usuario INT, IN p_id_reserva VARCHAR(20))
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;
    DECLARE v_codigo VARCHAR(10) DEFAULT NULL;
    DECLARE v_estado_hab VARCHAR(20) DEFAULT NULL;

    IF fn_tiene_permiso(p_id_usuario, 'CHECKIN_REGISTRAR') = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permiso denegado: su perfil no puede registrar check-in.';
    END IF;
    SELECT estado, codigo_habitacion INTO v_estado, v_codigo
    FROM reservas WHERE id_reserva = p_id_reserva FOR UPDATE;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva indicada no existe.';
    END IF;
    IF v_estado <> 'CONFIRMADA' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El check-in solo aplica a reservas en estado CONFIRMADA.';
    END IF;
    SELECT estado INTO v_estado_hab FROM habitaciones WHERE codigo = v_codigo FOR UPDATE;
    IF v_estado_hab IN ('OCUPADA', 'MANTENIMIENTO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La habitación no está disponible para ingresar (ocupada o en mantenimiento).';
    END IF;
    UPDATE reservas SET estado = 'EN_CURSO' WHERE id_reserva = p_id_reserva;
    UPDATE habitaciones SET estado = 'OCUPADA' WHERE codigo = v_codigo;
END$$

-- Check-out: cierra la reserva, deja la habitación LIBRE y emite la factura (correlativo atómico).
-- El pago aprobado se registra en la misma transacción desde Java antes de llamar a este procedimiento.
DROP PROCEDURE IF EXISTS sp_Reserva_CheckOut$$
CREATE PROCEDURE sp_Reserva_CheckOut(
    IN  p_id_usuario INT,
    IN  p_id_reserva VARCHAR(20),
    IN  p_subtotal DECIMAL(10,2),
    IN  p_igv DECIMAL(10,2),
    IN  p_total DECIMAL(10,2),
    OUT p_numero_factura VARCHAR(20))
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;
    DECLARE v_codigo VARCHAR(10) DEFAULT NULL;
    DECLARE v_correlativo INT;

    IF fn_tiene_permiso(p_id_usuario, 'CHECKOUT_REGISTRAR') = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permiso denegado: su perfil no puede registrar check-out.';
    END IF;
    SELECT estado, codigo_habitacion INTO v_estado, v_codigo
    FROM reservas WHERE id_reserva = p_id_reserva FOR UPDATE;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva indicada no existe.';
    END IF;
    IF v_estado <> 'EN_CURSO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El huésped no tiene una entrada registrada (check-in).';
    END IF;

    UPDATE reservas SET estado = 'FINALIZADA' WHERE id_reserva = p_id_reserva;
    UPDATE habitaciones SET estado = 'LIBRE' WHERE codigo = v_codigo;

    CALL sp_GenerarCorrelativo('FACTURA', v_correlativo);
    SET p_numero_factura = CONCAT('F001-', LPAD(v_correlativo, 4, '0'));
    INSERT INTO facturas (numero, id_reserva, subtotal, igv, total)
    VALUES (p_numero_factura, p_id_reserva, p_subtotal, p_igv, p_total);
END$$

DELIMITER ;

-- =============================================================================
-- 7. CUENTA MYSQL DE LA APLICACIÓN (mínimo privilegio; sin DROP, ALTER ni CREATE)
--    CAMBIE la clave de ejemplo y use la misma en config/hotel.properties.
-- =============================================================================
CREATE USER IF NOT EXISTS 'hotel_app'@'localhost' IDENTIFIED BY 'CambiarEstaClave_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON hotel_hospedaje.* TO 'hotel_app'@'localhost';
FLUSH PRIVILEGES;

-- =============================================================================
-- 8. CONSULTAS DE VERIFICACIÓN (resultados esperados entre paréntesis)
-- =============================================================================
SHOW TABLES;                                                             -- (15 tablas)

SELECT 'roles' AS tabla, COUNT(*) AS filas FROM roles                    -- (3)
UNION ALL SELECT 'permisos',          COUNT(*) FROM permisos             -- (24)
UNION ALL SELECT 'rol_permiso',       COUNT(*) FROM rol_permiso          -- (24 + 17 + 8 = 49)
UNION ALL SELECT 'usuarios',          COUNT(*) FROM usuarios             -- (3)
UNION ALL SELECT 'tipos_habitacion',  COUNT(*) FROM tipos_habitacion     -- (3)
UNION ALL SELECT 'categorias',        COUNT(*) FROM categorias           -- (3)
UNION ALL SELECT 'servicios',         COUNT(*) FROM servicios            -- (4)
UNION ALL SELECT 'paquetes',          COUNT(*) FROM paquetes             -- (3)
UNION ALL SELECT 'paquete_servicio',  COUNT(*) FROM paquete_servicio     -- (6)
UNION ALL SELECT 'habitaciones',      COUNT(*) FROM habitaciones         -- (6)
UNION ALL SELECT 'clientes',          COUNT(*) FROM clientes             -- (2)
UNION ALL SELECT 'configuracion',     COUNT(*) FROM configuracion;       -- (5)

-- Permisos por rol (matriz de acceso).
SELECT r.nombre AS rol, COUNT(*) AS permisos,
       GROUP_CONCAT(p.codigo ORDER BY p.codigo SEPARATOR ', ') AS detalle
FROM roles r
JOIN rol_permiso rp ON rp.id_rol = r.id_rol
JOIN permisos p     ON p.id_permiso = rp.id_permiso
GROUP BY r.nombre;

-- Llaves foráneas creadas.
SELECT table_name, constraint_name, referenced_table_name
FROM information_schema.referential_constraints
WHERE constraint_schema = 'hotel_hospedaje'
ORDER BY table_name, constraint_name;

-- Rutinas creadas (1 función + 9 procedimientos).
SELECT routine_type, routine_name
FROM information_schema.routines
WHERE routine_schema = 'hotel_hospedaje'
ORDER BY routine_type, routine_name;

-- Comprobación de permisos en la propia base: RECEPCION puede crear reservas (1) y no gestionar usuarios (0).
SELECT fn_tiene_permiso((SELECT id_usuario FROM usuarios WHERE usuario = 'recepcion'), 'RESERVA_CREAR')     AS recepcion_crea_reserva,
       fn_tiene_permiso((SELECT id_usuario FROM usuarios WHERE usuario = 'recepcion'), 'USUARIO_GESTIONAR') AS recepcion_gestiona_usuarios,
       fn_tiene_permiso((SELECT id_usuario FROM usuarios WHERE usuario = 'consulta'),  'RESERVA_CREAR')     AS consulta_crea_reserva;
