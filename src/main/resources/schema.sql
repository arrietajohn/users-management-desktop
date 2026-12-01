-- =============================================
-- Script DDL - Gestión de Usuarios y Niños (CEA)
-- Compatible con MySQL 8 / servicios externos
-- =============================================

CREATE DATABASE IF NOT EXISTS crud_usuarios
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crud_usuarios;

DROP TABLE IF EXISTS seguimientos;
DROP TABLE IF EXISTS ninos;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'MEMBER', 'REVIEWER') NOT NULL,
    status      ENUM('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED') NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ninos (
    identity_number   VARCHAR(15)  NOT NULL PRIMARY KEY,
    enrollment_number VARCHAR(150) NOT NULL,
    name              VARCHAR(100) NOT NULL,
    birth_date        DATE         NOT NULL,
    admission_date    DATE         NOT NULL,
    discharge_date    DATE         NULL,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE seguimientos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nino_identity   VARCHAR(15)  NOT NULL,
    seguimiento_date DATE        NOT NULL,
    professional    VARCHAR(100) NOT NULL,
    notes           VARCHAR(255) NOT NULL,
    status          ENUM('PENDIENTE', 'EN_PROCESO', 'CERRADO') NOT NULL DEFAULT 'PENDIENTE',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_seguimientos_nino
        FOREIGN KEY (nino_identity) REFERENCES ninos(identity_number)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

