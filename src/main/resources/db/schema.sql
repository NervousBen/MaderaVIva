CREATE DATABASE IF NOT EXISTS madera_viva
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE madera_viva;

CREATE TABLE IF NOT EXISTS comprador (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orden_fabricacion (
    codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(200) NOT NULL,
    cantidad INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    tipo VARCHAR(10) NOT NULL,
    comprador_codigo VARCHAR(8) NOT NULL,
    CONSTRAINT fk_orden_comprador
        FOREIGN KEY (comprador_codigo) REFERENCES comprador(codigo),
    CONSTRAINT chk_cantidad CHECK (cantidad BETWEEN 1 AND 100),
    CONSTRAINT chk_estado CHECK (estado IN ('Pendiente', 'En Proceso', 'Finalizada')),
    CONSTRAINT chk_tipo CHECK (tipo IN ('REPISA', 'CAJA'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_repisa (
    orden_codigo VARCHAR(8) PRIMARY KEY,
    largo INT NOT NULL,
    madera VARCHAR(10) NOT NULL,
    CONSTRAINT fk_repisa_orden
        FOREIGN KEY (orden_codigo) REFERENCES orden_fabricacion(codigo),
    CONSTRAINT chk_largo CHECK (largo BETWEEN 1 AND 500),
    CONSTRAINT chk_madera CHECK (madera IN ('pino', 'roble'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_caja (
    orden_codigo VARCHAR(8) PRIMARY KEY,
    tamano VARCHAR(10) NOT NULL,
    acabado VARCHAR(15) NOT NULL,
    CONSTRAINT fk_caja_orden
        FOREIGN KEY (orden_codigo) REFERENCES orden_fabricacion(codigo),
    CONSTRAINT chk_tamano CHECK (tamano IN ('pequena', 'grande')),
    CONSTRAINT chk_acabado CHECK (acabado IN ('natural', 'barnizado'))
) ENGINE=InnoDB;
