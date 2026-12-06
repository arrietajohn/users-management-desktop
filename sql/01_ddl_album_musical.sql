-- =============================================================================
-- 01_ddl_album_musical.sql  -  CEA "Álbum musical" (Ejercicio 13)
-- DDL: esquema de la base de datos. Motor: MySQL 8 (probado para Aiven for MySQL).
--
-- No fija el nombre de la base: ejecútelo conectado a la base destino
-- (en Aiven, "defaultdb" o la que usted cree). Es re-ejecutable: borra y recrea.
-- Orden de ejecución: 01_ddl -> 02_dml.
-- =============================================================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `reg_venta`;
DROP TABLE IF EXISTS `pista`;
DROP TABLE IF EXISTS `edicion`;
DROP TABLE IF EXISTS `coleccion`;
DROP TABLE IF EXISTS `cd_individual`;
DROP TABLE IF EXISTS `obra`;
DROP TABLE IF EXISTS `artista`;
DROP TABLE IF EXISTS `discografica`;

SET FOREIGN_KEY_CHECKS = 1;

-- ---- discografica ----
CREATE TABLE `discografica` (
  `nombre` varchar(100) NOT NULL,
  `pais_sede_cent` varchar(50) DEFAULT NULL,
  `calle` varchar(100) DEFAULT NULL,
  `codigo_postal` varchar(20) DEFAULT NULL,
  `numero` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- artista ----
CREATE TABLE `artista` (
  `nombre` varchar(100) NOT NULL,
  `pais_origen` varchar(50) DEFAULT NULL,
  `genero_musical` varchar(50) DEFAULT NULL,
  `tipo_artista` varchar(50) DEFAULT NULL,
  `num_integrantes` int DEFAULT NULL,
  `nombres_integrantes` text,
  PRIMARY KEY (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- obra ----
CREATE TABLE `obra` (
  `clave` varchar(50) NOT NULL,
  `nombre` varchar(100) DEFAULT NULL,
  `genero` varchar(50) DEFAULT NULL,
  `FK_id_comp_derechos` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`clave`),
  KEY `idx_obra_comp_derechos` (`FK_id_comp_derechos`),
  CONSTRAINT `fk_obra_discografica` FOREIGN KEY (`FK_id_comp_derechos`) REFERENCES `discografica` (`nombre`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- cd_individual ----
CREATE TABLE `cd_individual` (
  `clave_unica` varchar(50) NOT NULL,
  `pvp` decimal(10,2) DEFAULT NULL,
  `stock` int DEFAULT NULL,
  `stock_min` int DEFAULT NULL,
  PRIMARY KEY (`clave_unica`),
  KEY `idx_cd_pvp` (`pvp`),
  CONSTRAINT `fk_cd_obra` FOREIGN KEY (`clave_unica`) REFERENCES `obra` (`clave`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- coleccion ----
CREATE TABLE `coleccion` (
  `promotor` varchar(100) NOT NULL,
  `clave_unica` varchar(50) NOT NULL,
  `pvp` decimal(10,2) DEFAULT NULL,
  `stock` int DEFAULT NULL,
  `stock_min` int DEFAULT NULL,
  PRIMARY KEY (`promotor`,`clave_unica`),
  KEY `idx_coleccion_promotor` (`promotor`),
  KEY `fk_coleccion_obra` (`clave_unica`),
  CONSTRAINT `fk_coleccion_obra` FOREIGN KEY (`clave_unica`) REFERENCES `obra` (`clave`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- edicion ----
CREATE TABLE `edicion` (
  `id_edicion` int NOT NULL AUTO_INCREMENT,
  `FK_clave_obra` varchar(50) DEFAULT NULL,
  `FK_nombre_comp` varchar(100) DEFAULT NULL,
  `fecha_edicion` date DEFAULT NULL,
  PRIMARY KEY (`id_edicion`),
  KEY `idx_edicion_clave_obra` (`FK_clave_obra`),
  KEY `idx_edicion_nombre_comp` (`FK_nombre_comp`),
  CONSTRAINT `fk_edicion_discografica` FOREIGN KEY (`FK_nombre_comp`) REFERENCES `discografica` (`nombre`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_edicion_obra` FOREIGN KEY (`FK_clave_obra`) REFERENCES `obra` (`clave`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- pista ----
CREATE TABLE `pista` (
  `FK_clave_cd` varchar(50) NOT NULL,
  `num_pista` int NOT NULL,
  `titulo` varchar(100) DEFAULT NULL,
  `duracion` int DEFAULT NULL,
  PRIMARY KEY (`FK_clave_cd`,`num_pista`),
  KEY `idx_pista_clave_cd` (`FK_clave_cd`),
  CONSTRAINT `fk_pista_cd` FOREIGN KEY (`FK_clave_cd`) REFERENCES `cd_individual` (`clave_unica`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---- reg_venta ----
CREATE TABLE `reg_venta` (
  `id_venta` int NOT NULL,
  `clave_obra` varchar(50) NOT NULL,
  `fecha` datetime DEFAULT NULL,
  `cantidad` int DEFAULT NULL,
  `precio_venta` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id_venta`,`clave_obra`),
  KEY `idx_reg_venta_clave_obra` (`clave_obra`),
  CONSTRAINT `fk_regventa_obra` FOREIGN KEY (`clave_obra`) REFERENCES `obra` (`clave`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
