-- =============================================
-- DML - datos de prueba CEA (ninos + seguimientos)
-- Compatible con PostgreSQL / Supabase
-- =============================================

INSERT INTO users (id, name, email, password, role, status)
VALUES
('00000000-0000-0000-0000-000000000001', 'Administrador', 'admin@example.com', '$2a$12$placeholderHashReplaceWithRealBCryptHash', 'ADMIN', 'ACTIVE')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name;

INSERT INTO ninos (identity_number, enrollment_number, name, birth_date, admission_date, discharge_date) VALUES
('1001', 'ENR-2023-001', 'Ana Perez',      '2018-03-10', '2023-01-15', NULL),
('1002', 'ENR-2023-002', 'Luis Gomez',     '2017-07-22', '2023-02-20', '2024-06-30'),
('1003', 'ENR-2024-003', 'Maria Rodriguez','2019-11-05', '2024-03-01', NULL),
('1004', 'ENR-2024-004', 'Carlos Diaz',    '2016-01-30', '2024-04-10', '2025-01-15'),
('1005', 'ENR-2025-005', 'Sofia Martinez', '2020-05-18', '2025-02-01', NULL)
ON CONFLICT (identity_number) DO UPDATE SET
    enrollment_number = EXCLUDED.enrollment_number,
    name = EXCLUDED.name,
    birth_date = EXCLUDED.birth_date,
    admission_date = EXCLUDED.admission_date,
    discharge_date = EXCLUDED.discharge_date;

INSERT INTO seguimientos (nino_identity, seguimiento_date, professional, notes, status) VALUES
('1001', '2024-05-10', 'Dra. Ruiz', 'Valoracion inicial', 'CERRADO'),
('1001', '2025-01-12', 'Dra. Ruiz', 'Seguimiento semestral', 'EN_PROCESO'),
('1002', '2024-03-15', 'Ps. Lopez', 'Plan de egreso', 'CERRADO'),
('1003', '2024-06-02', 'Dra. Ruiz', 'Control nutricional', 'PENDIENTE'),
('1003', '2025-03-20', 'Ps. Lopez', 'Apoyo psicosocial', 'EN_PROCESO'),
('1004', '2024-11-01', 'Dr. Mesa',  'Evaluacion final', 'CERRADO'),
('1005', '2025-04-10', 'Dra. Ruiz', 'Ingreso y observacion', 'PENDIENTE');
