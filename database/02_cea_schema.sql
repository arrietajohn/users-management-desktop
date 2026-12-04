
-- CEA: Servicio Militar
-- Unidad 4 - Examen final
-- DDL: ampliacion de la base de datos

USE users_management;

-- 1. Cuerpos militares
CREATE TABLE IF NOT EXISTS military_corps (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 2. Unidades militares
CREATE TABLE IF NOT EXISTS military_units (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    unit_type VARCHAR(50) NOT NULL,
    creation_date DATE NOT NULL,
    corps_id INT NOT NULL,
    parent_unit_id INT NULL,
    FOREIGN KEY (corps_id)
        REFERENCES military_corps(id),
    FOREIGN KEY (parent_unit_id)
        REFERENCES military_units(id)
);

-- 3. Labores militares
CREATE TABLE IF NOT EXISTS military_roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

-- 4. Asignaciones de soldados
CREATE TABLE IF NOT EXISTS soldier_assignments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    soldier_id VARCHAR(64) CHARACTER SET utf8mb4
        COLLATE utf8mb4_0900_ai_ci NOT NULL,
    unit_id INT NOT NULL,
    role_id INT NOT NULL,
    assigned_date DATE NOT NULL,
    end_date DATE NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL,
    FOREIGN KEY (soldier_id)
        REFERENCES soldiers(id) ON DELETE CASCADE,
    FOREIGN KEY (unit_id)
        REFERENCES military_units(id),
    FOREIGN KEY (role_id)
        REFERENCES military_roles(id)
);

-- 5. Actividades de entrenamiento
CREATE TABLE IF NOT EXISTS training_activities (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(255),
    activity_date DATE NOT NULL,
    unit_id INT NOT NULL,
    leader_id VARCHAR(64) CHARACTER SET utf8mb4
        COLLATE utf8mb4_0900_ai_ci NOT NULL,
    FOREIGN KEY (unit_id)
        REFERENCES military_units(id),
    FOREIGN KEY (leader_id)
        REFERENCES soldiers(id)
);
