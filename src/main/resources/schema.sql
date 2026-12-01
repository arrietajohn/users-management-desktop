-- =============================================
-- Script DDL - Gestión de Usuarios y Niños (CEA)
-- Compatible con PostgreSQL / Supabase
-- =============================================

DROP TABLE IF EXISTS seguimientos;
DROP TABLE IF EXISTS ninos;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'MEMBER', 'REVIEWER')),
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('ACTIVE', 'INACTIVE', 'PENDING', 'BLOCKED')),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ninos (
    identity_number   VARCHAR(15)  NOT NULL PRIMARY KEY,
    enrollment_number VARCHAR(150) NOT NULL,
    name              VARCHAR(100) NOT NULL,
    birth_date        DATE         NOT NULL,
    admission_date    DATE         NOT NULL,
    discharge_date    DATE         NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE seguimientos (
    id               SERIAL       PRIMARY KEY,
    nino_identity    VARCHAR(15)  NOT NULL,
    seguimiento_date DATE         NOT NULL,
    professional     VARCHAR(100) NOT NULL,
    notes            VARCHAR(255) NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE' CHECK (status IN ('PENDIENTE', 'EN_PROCESO', 'CERRADO')),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_seguimientos_nino
        FOREIGN KEY (nino_identity) REFERENCES ninos(identity_number)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_ninos_updated_at
    BEFORE UPDATE ON ninos
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
