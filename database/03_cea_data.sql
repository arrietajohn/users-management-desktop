
-- CEA: Servicio Militar
-- Unidad 4 - Examen final
-- DML: datos ficticios de prueba
-- Ejecutar una sola vez

USE users_management;

START TRANSACTION;

-- Cuerpos militares
INSERT INTO military_corps (id, code, name, description)
VALUES
(101, 'EJC', 'Ejercito Nacional', 'Fuerza terrestre'),
(102, 'FAC', 'Fuerza Aerea', 'Componente aereo');

-- Unidades militares superiores
INSERT INTO military_units
(id, code, name, unit_type, creation_date, corps_id, parent_unit_id)
VALUES
(101, 'DIV01', 'Division de Infanteria',
 'DIVISION', '2010-01-15', 101, NULL),
(104, 'FAC01', 'Unidad Aerea No. 1',
 'UNIDAD AEREA', '2015-03-20', 102, NULL);

-- Batallones subordinados
INSERT INTO military_units
(id, code, name, unit_type, creation_date, corps_id, parent_unit_id)
VALUES
(102, 'BAT01', 'Batallon de Infanteria No. 1',
 'BATALLON', '2012-06-10', 101, 101),
(103, 'BAT02', 'Batallon de Infanteria No. 2',
 'BATALLON', '2014-08-25', 101, 101);

-- Labores militares
INSERT INTO military_roles
(id, code, name, description)
VALUES
(101, 'ROL01', 'Instructor', 'Formacion de soldados'),
(102, 'ROL02', 'Enfermero', 'Atencion y primeros auxilios'),
(103, 'ROL03', 'Conductor', 'Transporte'),
(104, 'ROL04', 'Tecnico', 'Mantenimiento de equipos');

-- Soldados ficticios
INSERT INTO soldiers (
    id, code, identity_document,
    first_name, second_name,
    first_surname, second_surname,
    birth_date, gender, initial_height,
    initial_weight, address, phone,
    email, military_rank
)
VALUES
('CEA001', 'MIL001', 'TEST001',
 'Carlos', 'Andres', 'Perez', 'Lopez',
 '2000-05-10', 'Masculino', 1.78, 75,
 'Direccion ficticia 1', '0000000001',
 'carlos@example.com', 'Sargento'),

('CEA002', 'MIL002', 'TEST002',
 'Juan', 'David', 'Martinez', 'Garcia',
 '2002-03-15', 'Masculino', 1.75, 70,
 'Direccion ficticia 2', '0000000002',
 'juan@example.com', 'Soldado'),

('CEA003', 'MIL003', 'TEST003',
 'Andres', 'Felipe', 'Rodriguez', 'Diaz',
 '2001-08-20', 'Masculino', 1.80, 78,
 'Direccion ficticia 3', '0000000003',
 'andres@example.com', 'Cabo'),

('CEA004', 'MIL004', 'TEST004',
 'Laura', 'Daniela', 'Gomez', 'Torres',
 '2002-04-12', 'Femenino', 1.68, 60,
 'Direccion ficticia 4', '0000000004',
 'laura@example.com', 'Soldado'),

('CEA005', 'MIL005', 'TEST005',
 'Miguel', 'Angel', 'Ruiz', 'Castro',
 '2000-09-18', 'Masculino', 1.76, 73,
 'Direccion ficticia 5', '0000000005',
 'miguel@example.com', 'Cabo');

-- Asignaciones militares
INSERT INTO soldier_assignments
(soldier_id, unit_id, role_id, assigned_date, status)
VALUES
('CEA001', 102, 101, '2025-01-10', 'ACTIVE'),
('CEA002', 102, 102, '2025-02-15', 'ACTIVE'),
('CEA003', 103, 103, '2025-03-20', 'INACTIVE'),
('CEA004', 104, 104, '2025-04-25', 'ACTIVE'),
('CEA005', 104, 101, '2025-05-30', 'ACTIVE');

-- Entrenamientos realizados el mes anterior
INSERT INTO training_activities
(code, name, description, activity_date, unit_id, leader_id)
VALUES
('ENT001', 'Entrenamiento fisico',
 'Acondicionamiento fisico',
 DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 10 DAY),
 102, 'CEA001'),

('ENT002', 'Primeros auxilios',
 'Capacitacion en atencion basica',
 DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 15 DAY),
 102, 'CEA001'),

('ENT003', 'Mantenimiento preventivo',
 'Formacion tecnica',
 DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 20 DAY),
 104, 'CEA005');

COMMIT;
