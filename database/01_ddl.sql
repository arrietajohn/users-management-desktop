-- =====================================================================
-- 01_ddl.sql  -  Definición de datos (DDL)  -  Caso de estudio: NÓMINA
-- Motor: MySQL 8 (compatible con Aiven for MySQL y TiDB Cloud)
--
-- Uso en un servicio remoto: la base ya existe (p. ej. "defaultdb" en Aiven),
-- por eso este script NO ejecuta CREATE DATABASE ni USE.
-- Es re-ejecutable: elimina y recrea las tablas del módulo de nómina.
-- =====================================================================

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS payroll_deductions;
DROP TABLE IF EXISTS payroll_lines;
DROP TABLE IF EXISTS payrolls;
DROP TABLE IF EXISTS deduction_brackets;
DROP TABLE IF EXISTS deduction_types;
DROP TABLE IF EXISTS salary_adjustments;
DROP TABLE IF EXISTS employee_cargos;
DROP TABLE IF EXISTS cargos;
DROP TABLE IF EXISTS contracts;
DROP TABLE IF EXISTS position_complements;
DROP TABLE IF EXISTS complements;
DROP TABLE IF EXISTS positions;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS employees;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Usuarios del sistema (control de acceso de la aplicación)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- Empleados (id = documento / DNI; bank_account = cuenta para la nómina)
-- ---------------------------------------------------------------------
CREATE TABLE employees (
    id            VARCHAR(20)  NOT NULL PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(16)  NOT NULL,
    address       VARCHAR(255) NOT NULL,
    bank_account  VARCHAR(20)  NOT NULL UNIQUE,
    status        ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Categorías contractuales: definen el sueldo base y el valor del trienio
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    id             INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(60)   NOT NULL UNIQUE,
    base_salary    DECIMAL(12,2) NOT NULL CHECK (base_salary > 0),
    trienio_amount DECIMAL(12,2) NOT NULL CHECK (trienio_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Puestos de destino y sus complementos (N:M)
-- ---------------------------------------------------------------------
CREATE TABLE positions (
    id    INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE complements (
    id      INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(80)   NOT NULL UNIQUE,
    amount  DECIMAL(12,2) NOT NULL CHECK (amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE position_complements (
    position_id   INT NOT NULL,
    complement_id INT NOT NULL,
    PRIMARY KEY (position_id, complement_id),
    CONSTRAINT fk_pc_position   FOREIGN KEY (position_id)   REFERENCES positions (id),
    CONSTRAINT fk_pc_complement FOREIGN KEY (complement_id) REFERENCES complements (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contratos: un empleado puede tener varios (incluso vigentes a la vez).
-- end_date NULL = contrato indefinido / vigente.
-- ---------------------------------------------------------------------
CREATE TABLE contracts (
    id           INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_id  VARCHAR(20) NOT NULL,
    category_id  INT         NOT NULL,
    position_id  INT         NOT NULL,
    start_date   DATE        NOT NULL,
    end_date     DATE        NULL,
    CONSTRAINT fk_contract_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT fk_contract_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_contract_position FOREIGN KEY (position_id) REFERENCES positions (id),
    CONSTRAINT ck_contract_dates CHECK (end_date IS NULL OR end_date >= start_date),
    INDEX idx_contract_employee (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Cargos (jefatura, gerencia, ...) y su ocupación por empleado en el tiempo
-- ---------------------------------------------------------------------
CREATE TABLE cargos (
    id                  INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(80)   NOT NULL UNIQUE,
    level               ENUM('JEFATURA', 'GERENCIA', 'OTRO') NOT NULL,
    monthly_complement  DECIMAL(12,2) NOT NULL CHECK (monthly_complement >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employee_cargos (
    id           INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_id  VARCHAR(20) NOT NULL,
    cargo_id     INT         NOT NULL,
    start_date   DATE        NOT NULL,
    end_date     DATE        NULL,
    CONSTRAINT fk_ec_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT fk_ec_cargo    FOREIGN KEY (cargo_id)    REFERENCES cargos (id),
    CONSTRAINT ck_ec_dates CHECK (end_date IS NULL OR end_date >= start_date),
    INDEX idx_ec_employee (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Historial de aumentos / ajustes salariales
-- ---------------------------------------------------------------------
CREATE TABLE salary_adjustments (
    id               INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_id      VARCHAR(20)   NOT NULL,
    previous_salary  DECIMAL(12,2) NOT NULL CHECK (previous_salary > 0),
    new_salary       DECIMAL(12,2) NOT NULL CHECK (new_salary > 0),
    adjustment_date  DATE          NOT NULL,
    reason           VARCHAR(120)  NOT NULL,
    CONSTRAINT fk_sa_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    INDEX idx_sa_date (adjustment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Deducciones: porcentaje fijo (PORCENTAJE) o por tramos (TRAMOS)
-- ---------------------------------------------------------------------
CREATE TABLE deduction_types (
    id          INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL UNIQUE,
    kind        ENUM('PORCENTAJE', 'TRAMOS') NOT NULL,
    percentage  DECIMAL(5,2) NULL      -- solo para kind = PORCENTAJE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE deduction_brackets (
    id                INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    deduction_type_id INT           NOT NULL,
    from_amount       DECIMAL(12,2) NOT NULL,
    to_amount         DECIMAL(12,2) NULL,   -- NULL = sin límite superior
    percentage        DECIMAL(5,2)  NOT NULL,
    CONSTRAINT fk_db_type FOREIGN KEY (deduction_type_id) REFERENCES deduction_types (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Nóminas mensuales emitidas, sus percepciones (líneas) y deducciones
--   payroll_lines.concept_type: BASE, COMPLEMENTO, TRIENIO, CARGO,
--                               NOCTURNO, FESTIVO
--   payroll_lines.quantity    : p. ej. número de trienios
-- ---------------------------------------------------------------------
CREATE TABLE payrolls (
    id               INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_id      VARCHAR(20)   NOT NULL,
    period_year      SMALLINT      NOT NULL,
    period_month     TINYINT       NOT NULL CHECK (period_month BETWEEN 1 AND 12),
    gross_amount     DECIMAL(12,2) NOT NULL,
    total_deductions DECIMAL(12,2) NOT NULL,
    net_amount       DECIMAL(12,2) NOT NULL,
    status           ENUM('DRAFT', 'APPROVED', 'ISSUED') NOT NULL DEFAULT 'DRAFT',
    issued_at        DATE          NOT NULL,
    CONSTRAINT fk_payroll_employee FOREIGN KEY (employee_id) REFERENCES employees (id),
    CONSTRAINT uq_payroll_period UNIQUE (employee_id, period_year, period_month),
    INDEX idx_payroll_period (period_year, period_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE payroll_lines (
    id            INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    payroll_id    INT           NOT NULL,
    concept_type  ENUM('BASE', 'COMPLEMENTO', 'TRIENIO', 'CARGO', 'NOCTURNO', 'FESTIVO') NOT NULL,
    description   VARCHAR(120)  NOT NULL,
    quantity      INT           NOT NULL DEFAULT 1,
    amount        DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_pl_payroll FOREIGN KEY (payroll_id) REFERENCES payrolls (id) ON DELETE CASCADE,
    INDEX idx_pl_concept (concept_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE payroll_deductions (
    id                INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    payroll_id        INT           NOT NULL,
    deduction_type_id INT           NOT NULL,
    amount            DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_pd_payroll FOREIGN KEY (payroll_id)        REFERENCES payrolls (id) ON DELETE CASCADE,
    CONSTRAINT fk_pd_type    FOREIGN KEY (deduction_type_id) REFERENCES deduction_types (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
