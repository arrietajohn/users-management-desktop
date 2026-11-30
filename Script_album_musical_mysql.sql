USE defaultdb;

-- =====================================================
-- 1. ARTISTAS
-- =====================================================
CREATE TABLE artistas (
    id_artista INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    pais VARCHAR(60) NOT NULL,
    estilo_musical VARCHAR(60) NULL,
    tipo VARCHAR(12) NOT NULL,
    CONSTRAINT artistas_pkey PRIMARY KEY (id_artista)
) ENGINE=InnoDB;

-- =====================================================
-- 2. OBRA
-- =====================================================
CREATE TABLE obra (
    clave_obra VARCHAR(20) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    nombre_compania_de_derechos VARCHAR(100) NULL,
    CONSTRAINT obra_pkey PRIMARY KEY (clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 3. COMPAÑÍAS DISCOGRÁFICAS
-- =====================================================
CREATE TABLE companias_discograficas (
    nombre VARCHAR(100) NOT NULL,
    calle VARCHAR(100) NULL,
    numero VARCHAR(10) NULL,
    pais VARCHAR(60) NULL,
    codigo_postal VARCHAR(10) NULL,
    CONSTRAINT companias_discograficas_pkey PRIMARY KEY (nombre)
) ENGINE=InnoDB;

-- =====================================================
-- 4. GÉNEROS
-- =====================================================
CREATE TABLE generos (
    id_genero INT NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    CONSTRAINT genero_pkey PRIMARY KEY (id_genero)
) ENGINE=InnoDB;

-- =====================================================
-- 5. VENTAS
-- =====================================================
CREATE TABLE ventas (
    id_venta INT NOT NULL,
    fecha DATE NOT NULL,
    total DOUBLE NOT NULL,
    CONSTRAINT ventas_pkey PRIMARY KEY (id_venta)
) ENGINE=InnoDB;

-- =====================================================
-- 6. CDS
-- =====================================================
CREATE TABLE cds (
    numero_cd INT NOT NULL,
    pvp DOUBLE NOT NULL,
    existencias INT NOT NULL,
    stock_minimo INT NULL,
    clave_obra VARCHAR(20) NULL,
    CONSTRAINT cd_numero_cd_key PRIMARY KEY (numero_cd),
    CONSTRAINT cds_clave_obra_unique UNIQUE (clave_obra),
    INDEX idx_cd_obra_clave (clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 7. COLECCIONES
-- =====================================================
CREATE TABLE colecciones (
    clave_obra VARCHAR(20) NULL,
    numero_coleccion INT NOT NULL,
    promotor VARCHAR(100) NULL,
    pvp DOUBLE NOT NULL,
    existencias INT NOT NULL,
    stock_minimo INT NULL,
    CONSTRAINT coleccion_numero_coleccion_key PRIMARY KEY (numero_coleccion),
    INDEX idx_coleccion_obra (clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 8. COMPUESTA_POR
-- =====================================================
CREATE TABLE compuesta_por (
    clave_coleccion INT NOT NULL,
    clave_cd INT NOT NULL,
    CONSTRAINT pk_compuesta_por PRIMARY KEY (clave_coleccion, clave_cd),
    INDEX idx_compuesta_por_cd (clave_cd),
    INDEX idx_compuesta_por_coleccion (clave_coleccion)
) ENGINE=InnoDB;

-- =====================================================
-- 9. DETALLE_VENTAS
-- =====================================================
CREATE TABLE detalle_ventas (
    id_venta INT NOT NULL,
    clave_coleccion INT NOT NULL,
    cantidad INT NOT NULL,
    CONSTRAINT pk_detalle_ventas PRIMARY KEY (id_venta, clave_coleccion),
    INDEX idx_detalle_ventas_colecciones (clave_coleccion),
    INDEX idx_detalle_ventas_ventas (id_venta)
) ENGINE=InnoDB;

-- =====================================================
-- 10. EDICIONES
-- =====================================================
CREATE TABLE ediciones (
    id_edicion INT NOT NULL,
    fecha_edicion DATE NOT NULL,
    numero_cd INT NULL,
    clave_obra VARCHAR(20) NOT NULL,
    nombre_compania VARCHAR(100) NULL,
    CONSTRAINT edicion_pkey PRIMARY KEY (id_edicion),
    INDEX idx_edicion_compania (nombre_compania),
    INDEX idx_obra_edicion (clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 11. GRUPOS
-- =====================================================
CREATE TABLE grupos (
    id_artista INT NOT NULL,
    numero_integrantes INT NULL,
    CONSTRAINT grupos_id_artista_unique PRIMARY KEY (id_artista)
) ENGINE=InnoDB;

-- =====================================================
-- 12. INDIVIDUOS
-- =====================================================
CREATE TABLE individuos (
    id_artista INT NOT NULL,
    nombre_artistico VARCHAR(100) NULL,
    CONSTRAINT pk_individuos PRIMARY KEY (id_artista)
) ENGINE=InnoDB;

-- =====================================================
-- 13. INTEGRANTES
-- =====================================================
CREATE TABLE integrantes (
    id_integrante INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    id_artista INT NOT NULL,
    CONSTRAINT integrantes_pkey PRIMARY KEY (id_integrante)
) ENGINE=InnoDB;

-- =====================================================
-- 14. OBRA_GENERO
-- =====================================================
CREATE TABLE obra_genero (
    clave_obra VARCHAR(20) NOT NULL,
    id_genero INT NOT NULL,
    CONSTRAINT pk_obra_genero PRIMARY KEY (clave_obra, id_genero),
    INDEX idx_genero (id_genero),
    INDEX idx_obra (clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 15. PARTICIPA_EN
-- =====================================================
CREATE TABLE participa_en (
    id_artista INT NOT NULL,
    clave_obra VARCHAR(20) NOT NULL,
    CONSTRAINT pk_participa_en PRIMARY KEY (id_artista, clave_obra)
) ENGINE=InnoDB;

-- =====================================================
-- 16. PISTAS
-- =====================================================
CREATE TABLE pistas (
    clave_obra_cd VARCHAR(20) NULL,
    numero_pista INT NOT NULL,
    titulo VARCHAR(150) NULL,
    duracion TIME NULL,
    CONSTRAINT pistas_pkey PRIMARY KEY (numero_pista),
    INDEX idx_pistas_cds (clave_obra_cd)
) ENGINE=InnoDB;

-- =====================================================
-- CLAVES FORÁNEAS
-- =====================================================

ALTER TABLE cds
  ADD CONSTRAINT fk_obra_cd
  FOREIGN KEY (clave_obra) REFERENCES obra (clave_obra)
  ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE colecciones
  ADD CONSTRAINT fk_obra_coleccion
  FOREIGN KEY (clave_obra) REFERENCES obra (clave_obra)
  ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE compuesta_por
  ADD CONSTRAINT fk_colecciones_compuesta_por
  FOREIGN KEY (clave_coleccion) REFERENCES colecciones (numero_coleccion)
  ON UPDATE CASCADE ON DELETE CASCADE,
  ADD CONSTRAINT fk_compuesta_por_cd
  FOREIGN KEY (clave_cd) REFERENCES cds (numero_cd)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE detalle_ventas
  ADD CONSTRAINT fk_detalle_venta_coleccion
  FOREIGN KEY (clave_coleccion) REFERENCES colecciones (numero_coleccion)
  ON UPDATE CASCADE ON DELETE RESTRICT,
  ADD CONSTRAINT fk_detalle_venta_venta
  FOREIGN KEY (id_venta) REFERENCES ventas (id_venta)
  ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE ediciones
  ADD CONSTRAINT fk_edicion_compania
  FOREIGN KEY (nombre_compania) REFERENCES companias_discograficas (nombre)
  ON UPDATE CASCADE ON DELETE SET NULL,
  ADD CONSTRAINT fk_edicion_obra
  FOREIGN KEY (clave_obra) REFERENCES obra (clave_obra)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE grupos
  ADD CONSTRAINT fk_grupo_artista
  FOREIGN KEY (id_artista) REFERENCES artistas (id_artista)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE individuos
  ADD CONSTRAINT fk_individuo_artista
  FOREIGN KEY (id_artista) REFERENCES artistas (id_artista)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE integrantes
  ADD CONSTRAINT fk_integrante_grupo_artista
  FOREIGN KEY (id_artista) REFERENCES grupos (id_artista)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE obra_genero
  ADD CONSTRAINT fk_obra_genero_genero
  FOREIGN KEY (id_genero) REFERENCES generos (id_genero)
  ON UPDATE CASCADE ON DELETE CASCADE,
  ADD CONSTRAINT fk_obra_genero_obra
  FOREIGN KEY (clave_obra) REFERENCES obra (clave_obra)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE participa_en
  ADD CONSTRAINT fk_artista_participa_en
  FOREIGN KEY (id_artista) REFERENCES artistas (id_artista)
  ON UPDATE CASCADE ON DELETE CASCADE,
  ADD CONSTRAINT fk_participa_en_obra
  FOREIGN KEY (clave_obra) REFERENCES obra (clave_obra)
  ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE pistas
  ADD CONSTRAINT fk_pista_cd
  FOREIGN KEY (clave_obra_cd) REFERENCES cds (clave_obra)
  ON UPDATE CASCADE ON DELETE SET NULL;

-- =====================================================
-- VERIFICACIÓN
-- =====================================================
SHOW TABLES;