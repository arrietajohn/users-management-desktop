-- ============================================================
-- DDL - CEA Ejercicio 23: Procesos Politicos
-- Sistema de contabilidad paralela de votos (elecciones de alcalde)
-- ============================================================
-- En el servicio remoto la base ya existe (se crea desde el panel del proveedor).
-- En local: CREATE DATABASE elecciones_alcalde; USE elecciones_alcalde;

CREATE TABLE comuna (
   comuna_id INT AUTO_INCREMENT PRIMARY KEY,
   nombre VARCHAR(60) NOT NULL UNIQUE,
   region VARCHAR(60) NOT NULL
);

CREATE TABLE partido (
   partido_id INT AUTO_INCREMENT PRIMARY KEY,
   nombre VARCHAR(80) NOT NULL UNIQUE,
   sigla VARCHAR(10) NOT NULL UNIQUE
);

CREATE TABLE candidato (
   candidato_id INT AUTO_INCREMENT PRIMARY KEY,
   dni VARCHAR(12) NOT NULL UNIQUE,
   nombre_completo VARCHAR(100) NOT NULL,
   partido_id INT NOT NULL,
   comuna_id INT NOT NULL,
   FOREIGN KEY (partido_id) REFERENCES partido(partido_id),
   FOREIGN KEY (comuna_id) REFERENCES comuna(comuna_id)
);

CREATE TABLE local_votacion (
   local_id INT AUTO_INCREMENT PRIMARY KEY,
   nombre VARCHAR(100) NOT NULL,
   direccion VARCHAR(120) NOT NULL,
   comuna_id INT NOT NULL,
   FOREIGN KEY (comuna_id) REFERENCES comuna(comuna_id)
);

CREATE TABLE mesa (
   mesa_id INT AUTO_INCREMENT PRIMARY KEY,
   numero INT NOT NULL,
   local_id INT NOT NULL,
   ubicacion VARCHAR(60) NOT NULL,
   tipo ENUM('HOMBRES', 'MUJERES') NOT NULL,
   votantes_registrados INT NOT NULL,
   votos_emitidos INT,
   votos_nulos INT,
   votos_blancos INT,
   escrutada BOOLEAN NOT NULL DEFAULT FALSE,
   UNIQUE (local_id, numero),
   FOREIGN KEY (local_id) REFERENCES local_votacion(local_id)
);

CREATE TABLE vocal (
   vocal_id INT AUTO_INCREMENT PRIMARY KEY,
   rut VARCHAR(12) NOT NULL UNIQUE,
   nombre_completo VARCHAR(100) NOT NULL,
   mesa_id INT NOT NULL,
   cargo ENUM('PRESIDENTE', 'SECRETARIO', 'VOCAL') NOT NULL,
   FOREIGN KEY (mesa_id) REFERENCES mesa(mesa_id)
);

CREATE TABLE apoderado (
   apoderado_id INT AUTO_INCREMENT PRIMARY KEY,
   rut VARCHAR(12) NOT NULL UNIQUE,
   nombre_completo VARCHAR(100) NOT NULL,
   telefono VARCHAR(15),
   partido_id INT NOT NULL,
   FOREIGN KEY (partido_id) REFERENCES partido(partido_id)
);

-- Un apoderado puede estar en varias mesas y una mesa puede tener varios apoderados
CREATE TABLE apoderado_mesa (
   apoderado_id INT NOT NULL,
   mesa_id INT NOT NULL,
   PRIMARY KEY (apoderado_id, mesa_id),
   FOREIGN KEY (apoderado_id) REFERENCES apoderado(apoderado_id),
   FOREIGN KEY (mesa_id) REFERENCES mesa(mesa_id)
);

-- Votos de cada candidato en cada mesa escrutada (acta de escrutinio)
CREATE TABLE escrutinio (
   mesa_id INT NOT NULL,
   candidato_id INT NOT NULL,
   votos INT NOT NULL CHECK (votos >= 0),
   PRIMARY KEY (mesa_id, candidato_id),
   FOREIGN KEY (mesa_id) REFERENCES mesa(mesa_id),
   FOREIGN KEY (candidato_id) REFERENCES candidato(candidato_id)
);

-- Registro de la llamada del apoderado a la central del partido
CREATE TABLE transmision (
   transmision_id INT AUTO_INCREMENT PRIMARY KEY,
   apoderado_id INT NOT NULL,
   mesa_id INT NOT NULL,
   fecha_hora DATETIME NOT NULL,
   operador_central VARCHAR(60) NOT NULL,
   FOREIGN KEY (apoderado_id, mesa_id) REFERENCES apoderado_mesa(apoderado_id, mesa_id)
);

-- Regla del caso: un apoderado maximo en 2 mesas y ambas del mismo local
DELIMITER //
CREATE TRIGGER trg_apoderado_max_dos_mesas
BEFORE INSERT ON apoderado_mesa
FOR EACH ROW
BEGIN
   DECLARE total INT;
   DECLARE otros_locales INT;
   SELECT COUNT(*) INTO total FROM apoderado_mesa WHERE apoderado_id = NEW.apoderado_id;
   IF total >= 2 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un apoderado no puede estar en mas de dos mesas';
   END IF;
   SELECT COUNT(*) INTO otros_locales
   FROM apoderado_mesa am JOIN mesa m ON m.mesa_id = am.mesa_id
   WHERE am.apoderado_id = NEW.apoderado_id
     AND m.local_id <> (SELECT local_id FROM mesa WHERE mesa_id = NEW.mesa_id);
   IF otros_locales > 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Las dos mesas del apoderado deben estar en el mismo local';
   END IF;
END //
DELIMITER ;

-- Tabla de usuarios del proyecto base (casos de uso de User)
CREATE TABLE IF NOT EXISTS users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN', 'MEMBER', 'REVIEWER') NOT NULL,
    status      ENUM('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED') NOT NULL DEFAULT 'PENDING',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
