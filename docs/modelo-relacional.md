# Modelo relacional – Caso de estudio Nómina

Notación: **PK** clave primaria · *FK* clave foránea · `UK` única.
Coincide con `database/01_ddl.sql` (DER en `docs/DER.png`).

| Relación | Atributos |
|---|---|
| **employees** | **id** (DNI), first_name, last_name, phone, address, bank_account `UK`, status, created_at, updated_at |
| **categories** | **id**, name `UK`, base_salary, trienio_amount |
| **positions** | **id**, name `UK` |
| **complements** | **id**, name `UK`, amount |
| **position_complements** | **position_id** *FK→positions*, **complement_id** *FK→complements* (PK compuesta) |
| **contracts** | **id**, employee_id *FK→employees*, category_id *FK→categories*, position_id *FK→positions*, start_date, end_date (NULL = indefinido) |
| **cargos** | **id**, name `UK`, level (JEFATURA/GERENCIA/OTRO), monthly_complement |
| **employee_cargos** | **id**, employee_id *FK→employees*, cargo_id *FK→cargos*, start_date, end_date |
| **salary_adjustments** | **id**, employee_id *FK→employees*, previous_salary, new_salary, adjustment_date, reason |
| **deduction_types** | **id**, name `UK`, kind (PORCENTAJE/TRAMOS), percentage |
| **deduction_brackets** | **id**, deduction_type_id *FK→deduction_types*, from_amount, to_amount (NULL = sin límite), percentage |
| **payrolls** | **id**, employee_id *FK→employees*, period_year, period_month, gross_amount, total_deductions, net_amount, status, issued_at — `UK`(employee_id, period_year, period_month) |
| **payroll_lines** | **id**, payroll_id *FK→payrolls*, concept_type (BASE/COMPLEMENTO/TRIENIO/CARGO/NOCTURNO/FESTIVO), description, quantity, amount |
| **payroll_deductions** | **id**, payroll_id *FK→payrolls*, deduction_type_id *FK→deduction_types*, amount |
| **users** | **id**, name, email `UK`, password (hash), role, status, created_at, updated_at *(control de acceso; sin relación con nómina)* |

## Cardinalidades
- employees 1—N contracts · categories 1—N contracts · positions 1—N contracts
- positions N—M complements (vía position_complements)
- employees 1—N employee_cargos · cargos 1—N employee_cargos
- employees 1—N salary_adjustments · employees 1—N payrolls
- payrolls 1—N payroll_lines · payrolls 1—N payroll_deductions · deduction_types 1—N payroll_deductions / deduction_brackets

## Tablas usadas por cada consulta
| Consulta | Tablas |
|---|---|
| Q1 | employees, contracts, categories |
| Q2 | payrolls, employees, payroll_lines, contracts |
| Q3 | employee_cargos, employees, cargos |
| Q4 | payrolls, employees, payroll_lines |
| Q5 | salary_adjustments, employees |
