-- Base de datos del Sistema de Gestión de Hospedaje (MySQL 8.x)
-- Mismo estilo que la base "empresa" de AppEmpresa: tablas en plural,
-- tabla "control" para correlativos y procedimientos almacenados sp_*.
-- Ejecutar completo en MySQL Workbench.

CREATE DATABASE IF NOT EXISTS hotel_hospedaje
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hotel_hospedaje;

CREATE TABLE IF NOT EXISTS control (
    parametro VARCHAR(30) NOT NULL,
    valor     INT         NOT NULL,
    PRIMARY KEY (parametro)
);

INSERT IGNORE INTO control (parametro, valor) VALUES ('Reservas', 1);

CREATE TABLE IF NOT EXISTS clientes (
    idcliente   VARCHAR(20)  NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    corporativo BOOLEAN      NOT NULL DEFAULT FALSE,
    PRIMARY KEY (idcliente)
);

CREATE TABLE IF NOT EXISTS habitaciones (
    codigo      VARCHAR(10)   NOT NULL,
    tipo        VARCHAR(20)   NOT NULL,
    piso        INT           NOT NULL,
    capacidad   INT           NOT NULL,
    preciobase  DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (codigo)
);

CREATE TABLE IF NOT EXISTS reservas (
    idreserva         VARCHAR(20)  NOT NULL,
    idcliente         VARCHAR(20)  NOT NULL,
    codigohabitacion  VARCHAR(10)  NOT NULL,
    fechaentrada      DATE         NOT NULL,
    fechasalida       DATE         NOT NULL,
    numerohuespedes   INT          NOT NULL,
    solicitudespecial VARCHAR(255) NOT NULL DEFAULT '',
    PRIMARY KEY (idreserva),
    CONSTRAINT fk_reservas_clientes     FOREIGN KEY (idcliente)        REFERENCES clientes (idcliente),
    CONSTRAINT fk_reservas_habitaciones FOREIGN KEY (codigohabitacion) REFERENCES habitaciones (codigo)
);

-- ---------------------------------------------------------------------
-- Procedimientos almacenados (insertan o actualizan si el id ya existe)
-- ---------------------------------------------------------------------
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_Cliente_Guardar$$
CREATE PROCEDURE sp_Cliente_Guardar(
    IN p_id VARCHAR(20), IN p_nombre VARCHAR(100), IN p_corporativo BOOLEAN)
BEGIN
    INSERT INTO clientes (idcliente, nombre, corporativo)
    VALUES (p_id, p_nombre, p_corporativo)
    ON DUPLICATE KEY UPDATE nombre = p_nombre, corporativo = p_corporativo;
END$$

DROP PROCEDURE IF EXISTS sp_Habitacion_Guardar$$
CREATE PROCEDURE sp_Habitacion_Guardar(
    IN p_codigo VARCHAR(10), IN p_tipo VARCHAR(20), IN p_piso INT,
    IN p_capacidad INT, IN p_preciobase DECIMAL(10,2))
BEGIN
    INSERT INTO habitaciones (codigo, tipo, piso, capacidad, preciobase)
    VALUES (p_codigo, p_tipo, p_piso, p_capacidad, p_preciobase)
    ON DUPLICATE KEY UPDATE tipo = p_tipo, piso = p_piso,
                            capacidad = p_capacidad, preciobase = p_preciobase;
END$$

DROP PROCEDURE IF EXISTS sp_Reserva_Guardar$$
CREATE PROCEDURE sp_Reserva_Guardar(
    IN p_id VARCHAR(20), IN p_idcliente VARCHAR(20), IN p_codigohabitacion VARCHAR(10),
    IN p_entrada DATE, IN p_salida DATE, IN p_huespedes INT, IN p_solicitud VARCHAR(255))
BEGIN
    INSERT INTO reservas (idreserva, idcliente, codigohabitacion, fechaentrada,
                          fechasalida, numerohuespedes, solicitudespecial)
    VALUES (p_id, p_idcliente, p_codigohabitacion, p_entrada, p_salida, p_huespedes, p_solicitud)
    ON DUPLICATE KEY UPDATE idcliente = p_idcliente, codigohabitacion = p_codigohabitacion,
                            fechaentrada = p_entrada, fechasalida = p_salida,
                            numerohuespedes = p_huespedes, solicitudespecial = p_solicitud;
END$$

DELIMITER ;
