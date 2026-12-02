-- =====================================================================
-- 02_dml.sql  -  Datos de prueba (DML)  -  Caso de estudio: NÓMINA
-- Ejecutar DESPUÉS de 01_ddl.sql. Solo datos ficticios; sin contraseñas.
-- Nómina de ejemplo: octubre de 2026 (emitida el 2026-10-31).
-- =====================================================================

INSERT INTO employees (id, first_name, last_name, phone, address, bank_account, status) VALUES
  ('1047382910', 'Laura', 'Gomez Perez', '3001234567', 'Calle 10 # 5-20, Cartagena', '12345678901', 'ACTIVE'),
  ('1098765432', 'Carlos', 'Mendoza Ruiz', '3109876543', 'Carrera 7 # 12-30, Cartagena', '98765432109', 'ACTIVE'),
  ('1123456789', 'Marta', 'Torres Ortega', '3205551122', 'Av. Pedro de Heredia # 45-10', '55512345678', 'INACTIVE'),
  ('1055667788', 'Sofia', 'Herrera Vega', '3157778899', 'Barrio Manga, Cra 21 # 25-40', '11122233344', 'ACTIVE'),
  ('1077889900', 'Pedro', 'Castillo Rios', '3012223344', 'Calle 30 # 17-55, Turbaco', '22233344455', 'ACTIVE'),
  ('1033221100', 'Ana', 'Beltran Diaz', '3224445566', 'Urb. Los Alpes Mz 4 Casa 8', '33344455566', 'ACTIVE');

INSERT INTO categories (id, name, base_salary, trienio_amount) VALUES
  (1, 'Junior', 2500000, 80000),
  (2, 'Semi-senior', 3800000, 120000),
  (3, 'Senior', 5500000, 180000),
  (4, 'Directivo', 8500000, 250000);

INSERT INTO positions (id, name) VALUES
  (1, 'Desarrollador'),
  (2, 'Analista de calidad'),
  (3, 'Operador de soporte');

INSERT INTO complements (id, name, amount) VALUES
  (1, 'Auxilio de conectividad', 120000),
  (2, 'Bono de certificacion', 150000),
  (3, 'Prima de disponibilidad', 200000);

INSERT INTO position_complements (position_id, complement_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3);

INSERT INTO contracts (employee_id, category_id, position_id, start_date, end_date) VALUES
  ('1047382910', 3, 1, '2016-03-01', NULL),
  ('1098765432', 1, 2, '2019-01-10', '2021-06-14'),
  ('1098765432', 2, 2, '2021-06-15', NULL),
  ('1123456789', 1, 3, '2019-02-01', '2025-12-31'),
  ('1055667788', 4, 1, '2012-09-01', NULL),
  ('1077889900', 2, 3, '2023-01-10', NULL),
  ('1077889900', 1, 1, '2024-05-01', NULL),
  ('1033221100', 1, 2, '2025-08-01', NULL);

INSERT INTO cargos (id, name, level, monthly_complement) VALUES
  (1, 'Jefe de Desarrollo', 'JEFATURA', 600000),
  (2, 'Gerente de Tecnologia', 'GERENCIA', 1200000),
  (3, 'Jefe de Soporte', 'JEFATURA', 500000),
  (4, 'Lider de Proyecto', 'OTRO', 300000);

INSERT INTO employee_cargos (employee_id, cargo_id, start_date, end_date) VALUES
  ('1047382910', 1, '2023-04-01', NULL),
  ('1055667788', 2, '2020-01-15', NULL),
  ('1098765432', 3, '2024-02-01', NULL),
  ('1077889900', 3, '2022-03-01', '2025-06-30'),
  ('1033221100', 4, '2026-02-01', NULL),
  ('1123456789', 3, '2021-01-01', '2023-12-31');

INSERT INTO salary_adjustments (employee_id, previous_salary, new_salary, adjustment_date, reason) VALUES
  ('1047382910', 5200000, 5500000, '2026-09-10', 'Ajuste por desempeno'),
  ('1098765432', 3500000, 3800000, '2026-10-15', 'Promocion a Semi-senior'),
  ('1055667788', 8000000, 8500000, '2026-11-03', 'Ajuste anual directivos'),
  ('1077889900', 3500000, 3800000, '2026-02-01', 'Ajuste anual'),
  ('1033221100', 2400000, 2500000, '2026-03-01', 'Ajuste por mercado');

INSERT INTO deduction_types (id, name, kind, percentage) VALUES
  (1, 'Aporte a salud', 'PORCENTAJE', 4.00),
  (2, 'Aporte a pension', 'PORCENTAJE', 4.00),
  (3, 'Retencion en la fuente', 'TRAMOS', NULL);

INSERT INTO deduction_brackets (deduction_type_id, from_amount, to_amount, percentage) VALUES
  (3, 0, 5000000, 0.00),
  (3, 5000000, 8000000, 19.00),
  (3, 8000000, NULL, 28.00);

INSERT INTO payrolls (id, employee_id, period_year, period_month, gross_amount, total_deductions, net_amount, status, issued_at) VALUES
  (1, '1047382910', 2026, 10, 6760000, 875200.00, 5884800.00, 'ISSUED', '2026-10-31'),
  (2, '1098765432', 2026, 10, 4960000, 396800.00, 4563200.00, 'ISSUED', '2026-10-31'),
  (3, '1055667788', 2026, 10, 10820000, 2225200.00, 8594800.00, 'ISSUED', '2026-10-31'),
  (4, '1077889900', 2026, 10, 4270000, 341600.00, 3928400.00, 'ISSUED', '2026-10-31'),
  (5, '1033221100', 2026, 10, 3025000, 242000.00, 2783000.00, 'ISSUED', '2026-10-31');

INSERT INTO payroll_lines (payroll_id, concept_type, description, quantity, amount) VALUES
  (1, 'BASE', 'Sueldo base categoria Senior', 1, 5500000),
  (1, 'COMPLEMENTO', 'Complemento de puesto', 1, 120000),
  (1, 'TRIENIO', 'Trienios por antiguedad', 3, 540000),
  (1, 'CARGO', 'Complemento por cargo', 1, 600000),
  (2, 'BASE', 'Sueldo base categoria Semi-senior', 1, 3800000),
  (2, 'COMPLEMENTO', 'Complemento de puesto', 1, 150000),
  (2, 'TRIENIO', 'Trienios por antiguedad', 2, 240000),
  (2, 'CARGO', 'Complemento por cargo', 1, 500000),
  (2, 'NOCTURNO', 'Recargo nocturno octubre', 1, 180000),
  (2, 'FESTIVO', 'Recargo dias festivos octubre', 1, 90000),
  (3, 'BASE', 'Sueldo base categoria Directivo', 1, 8500000),
  (3, 'COMPLEMENTO', 'Complemento de puesto', 1, 120000),
  (3, 'TRIENIO', 'Trienios por antiguedad', 4, 1000000),
  (3, 'CARGO', 'Complemento por cargo', 1, 1200000),
  (4, 'BASE', 'Sueldo base categoria Semi-senior', 1, 3800000),
  (4, 'COMPLEMENTO', 'Complemento de puesto', 1, 200000),
  (4, 'TRIENIO', 'Trienios por antiguedad', 1, 120000),
  (4, 'NOCTURNO', 'Recargo nocturno octubre', 1, 150000),
  (5, 'BASE', 'Sueldo base categoria Junior', 1, 2500000),
  (5, 'COMPLEMENTO', 'Complemento de puesto', 1, 150000),
  (5, 'CARGO', 'Complemento por cargo', 1, 300000),
  (5, 'FESTIVO', 'Recargo dias festivos octubre', 1, 75000);

INSERT INTO payroll_deductions (payroll_id, deduction_type_id, amount) VALUES
  (1, 1, 270400.00),
  (1, 2, 270400.00),
  (1, 3, 334400.00),
  (2, 1, 198400.00),
  (2, 2, 198400.00),
  (2, 3, 0.00),
  (3, 1, 432800.00),
  (3, 2, 432800.00),
  (3, 3, 1359600.00),
  (4, 1, 170800.00),
  (4, 2, 170800.00),
  (4, 3, 0.00),
  (5, 1, 121000.00),
  (5, 2, 121000.00),
  (5, 3, 0.00);
