-- =============================================
-- Script DML - Datos de prueba
-- Gestión de Usuarios y TFC
-- =============================================

-- 1. Usuarios de prueba
INSERT INTO users (id, name, email, password, role, status)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'Administrador', 'admin@example.com', '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'ADMIN', 'ACTIVE'),
    ('00000000-0000-0000-0000-000000000002', 'Coordinador Académico', 'coordinador@unicartagena.edu.co', '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'REVIEWER', 'ACTIVE'),
    ('00000000-0000-0000-0000-000000000003', 'Ashlee Rubio', 'ashlee.rubio@unicartagena.edu.co', '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'MEMBER', 'ACTIVE')
    ON DUPLICATE KEY UPDATE id = id;

-- 2. Profesores (Directores de TFC)
INSERT INTO teachers (id, dni, name, address, status)
VALUES
    ('t-001', '1047456123', 'Dr. Carlos Mendoza', 'Av. Pedro de Heredia #45-12, Cartagena', 'ACTIVE'),
    ('t-002', '73198452', 'Dra. Laura Gómez', 'Calle del Arsenal #8-30, Cartagena', 'ACTIVE'),
    ('t-003', '45678912', 'Ing. Jhon Arrieta', 'Barrio Manga, Calle 25 #18-40, Cartagena', 'ACTIVE'),
    ('t-004', '91234567', 'Dra. Sofía Martínez', 'Bocagrande, Cra 3 #6-15, Cartagena', 'INACTIVE')
    ON DUPLICATE KEY UPDATE id = id;

-- 3. Trabajos de Fin de Carrera (TFC)
INSERT INTO tfcs (id, title, description, advisor_id, status)
VALUES
    ('tfc-001', 'Sistema de Gestión TFC con Arquitectura Hexagonal', 'Implementación de un sistema académico aplicando DDD y arquitectura hexagonal en Java.', 't-001', 'APPROVED'),
    ('tfc-002', 'Análisis Predictivo de Deserción Estudiantil', 'Modelo de aprendizaje automático para detectar riesgo de deserción en ingeniería.', 't-001', 'PROPOSED'),
    ('tfc-003', 'Plataforma IoT para Monitoreo Ambiental en la Bahía', 'Red de sensores inalámbricos para medir calidad del agua en Cartagena.', 't-002', 'APPROVED'),
    ('tfc-004', 'Aplicación Móvil de Turismo Histórico', 'Guía interactiva con realidad aumentada para el centro histórico.', 't-002', 'REJECTED'),
    ('tfc-005', 'Automatización de Pruebas en Microservicios', 'Framework de pruebas de integración continua para arquitecturas distribuidas.', 't-003', 'APPROVED'),
    ('tfc-006', 'Gestión Documental Basada en Blockchain', 'Sistema de verificación inmutable de certificados académicos universitarios.', 't-003', 'PROPOSED')
    ON DUPLICATE KEY UPDATE id = id;