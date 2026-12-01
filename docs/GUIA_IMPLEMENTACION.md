# Guía para entender lo implementado

Esta guía resume qué se hizo en el proyecto para cumplir el examen: consultas CEA, BD remota, exportación con Strategy y notificación por correo, manteniendo la arquitectura hexagonal.

## 1. Contexto del proyecto

- Proyecto base: `users-management-desktop` con Java 17, Maven, arquitectura hexagonal y DDD.
- Ya existían casos de uso de `User` y `Nino` por consola.
- Se agregó la funcionalidad de examen sin convertir la app en REST: todo se ejecuta desde el menú de consola.

## 2. Qué se agregó

### Base de datos / CEA

- Se mantuvo la entidad CEA `Nino`.
- Se agregó la tabla `seguimientos` para permitir consultas con cruce entre tablas.
- Scripts:
  - `src/main/resources/schema.sql`: DDL.
  - `src/main/resources/data.sql`: DML con datos de prueba.

### Consultas CEA

Se implementaron 5 consultas accesibles desde la opción `12. CEA reports (queries/export/email)`:

| Código | Consulta | Filtros | Tipo | Resultado esperado con `data.sql` |
|---|---|---|---|---|
| Q1 | Niños activos | Ninguno | Filtro simple | 1001 Ana, 1003 Maria, 1005 Sofia |
| Q2 | Niños egresados por rango de fechas | `from`, `to` | Parametrizada | 2024-01-01 a 2024-12-31 => 1002 Luis |
| Q3 | Seguimientos por niño | `identityNumber` | JOIN | 1001 => 2 seguimientos |
| Q4 | Niños atendidos por profesional | `professional` | JOIN + agregación | Dra. Ruiz => Ana(2), Maria(1), Sofia(1) |
| Q5 | Resumen de admisiones por año | Ninguno | Agregación | 2023:2(1,1), 2024:2(1,1), 2025:1(1,0) |

Las consultas usan SQL con JDBC y `PreparedStatement` para valores ingresados por usuario.

### Exportación

Se implementó el patrón Strategy:

- Contrato común: `ReportExporterPort`.
- Implementaciones: JSON, XLSX, PDF, CSV.
- Servicio de aplicación selecciona el exportador por formato.

### Notificación por correo

- Se reutiliza `EmailSenderPort` y `JavaMailEmailSenderAdapter`.
- Se agregó un adaptador de notificación de reportes que envía: nombre de consulta, fecha, formato y cantidad de registros.
- Si falla el correo, se conserva el archivo exportado y se informa el error de notificación por separado.

## 3. Mapa de arquitectura

### Capa de aplicación

**Puertos de entrada**

- `application/port/in/report/ExecuteNinoReportUseCase.java`

**Puertos de salida**

- `application/port/out/report/NinoReportQueryPort.java`
- `application/port/out/report/ReportExporterPort.java`
- `application/port/out/report/ReportNotificationPort.java`

**Servicios / DTOs**

- `application/service/report/ExecuteNinoReportService.java`
- `application/service/report/ReportExportService.java`
- `application/service/report/ReportNotificationService.java`
- `application/service/dto/report/ReportResult.java`
- `application/service/dto/report/ReportColumn.java`
- `application/service/dto/report/ReportExportRequest.java`
- `application/service/dto/report/ReportExportResponse.java`
- `application/service/dto/report/ReportNotificationRequest.java`

### Capa de infraestructura

**Persistencia JDBC**

- `infrastructure/adapter/persistence/report/NinoReportQueryMySQLAdapter.java`

**Exportadores Strategy**

- `infrastructure/adapter/export/JsonReportExporterAdapter.java`
- `infrastructure/adapter/export/XlsxReportExporterAdapter.java`
- `infrastructure/adapter/export/PdfReportExporterAdapter.java`
- `infrastructure/adapter/export/CsvReportExporterAdapter.java`

**Correo**

- `infrastructure/adapter/email/EmailReportNotificationAdapter.java`
- Reutiliza: `infrastructure/adapter/email/JavaMailEmailSenderAdapter.java`

**Consola / entrada**

- `infrastructure/entrypoint/desktop/cli/menu/MenuOption.java`
- `infrastructure/entrypoint/desktop/cli/handler/report/ReportsMenuHandler.java`
- `infrastructure/entrypoint/desktop/cli/io/ReportResponsePrinter.java`
- `infrastructure/entrypoint/desktop/controller/ReportController.java`
- `infrastructure/entrypoint/desktop/cli/UserManagementCli.java`
- `infrastructure/config/DependencyContainer.java`
- `Main.java`

## 4. Flujo de ejecución

### Flujo de consulta

1. El usuario elige `12` en el menú principal.
2. `UserManagementCli` delega a `ReportsMenuHandler`.
3. El handler pide filtros si la consulta los necesita.
4. El handler llama a `ReportController`.
5. `ReportController` llama a `ExecuteNinoReportUseCase`.
6. `ExecuteNinoReportService` valida filtros básicos y delega a `NinoReportQueryPort`.
7. `NinoReportQueryMySQLAdapter` ejecuta SQL con JDBC + `PreparedStatement`.
8. El resultado vuelve como `ReportResult` y se imprime en consola.

### Flujo de exportación

1. Después de mostrar la consulta, el handler pregunta si se desea exportar.
2. El usuario elige formato: `json`, `xlsx`, `pdf` o `csv`.
3. `ReportController` llama a `ReportExportService`.
4. `ReportExportService` selecciona el `ReportExporterPort` correcto (Strategy).
5. El adaptador genera el archivo en la ruta indicada.

### Flujo de notificación

1. Si la exportación fue exitosa, el handler pregunta si desea enviar correo.
2. `ReportController` crea `ReportNotificationRequest`.
3. `ReportNotificationService` valida destinatario y llama a `ReportNotificationPort`.
4. `EmailReportNotificationAdapter` construye el mensaje y usa `EmailSenderPort`.
5. `JavaMailEmailSenderAdapter` envía por SMTP.
6. Si falla el correo, se captura la excepción, se conserva el archivo exportado y se muestra el error.

## 5. Por qué cumple el examen

- **5 consultas CEA**: Q1-Q5 implementadas y documentadas.
- **Filtros parametrizados**: Q2, Q3, Q4.
- **Cruce entre tablas**: Q3 y Q4 usan `JOIN` entre `ninos` y `seguimientos`.
- **Agregación**: Q4 (`COUNT`, `MAX`) y Q5 (`GROUP BY YEAR`, `SUM/COUNT`).
- **SQL + JDBC sin ORM**: `PreparedStatement` en adaptador MySQL.
- **BD externa**: configurable por `application.properties`; scripts DDL/DML incluidos.
- **Strategy**: `ReportExporterPort` + exportadores por formato.
- **Correo externo SMTP**: reutiliza `EmailSenderPort`/JavaMail, configurable para Brevo u otro proveedor.
- **Manejo de fallos**: errores de reporte/export/notificación se capturan y la app vuelve al menú.

## 6. Cómo probar rápidamente

1. Configura `application.properties` con BD y SMTP de prueba.
2. Ejecuta `schema.sql` y `data.sql`.
3. Compila:
   ```powershell
   & 'C:\Users\Songu\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -q -DskipTests package
   ```
4. Ejecuta `com.jcaa.usersmanagement.Main`.
5. Entra a opción `12`.
6. Ejecuta Q1-Q5.
7. Exporta una consulta a JSON, XLSX y PDF.
8. Envía notificación.
9. Prueba un fallo (BD apagada o SMTP inválido) y verifica que la app lo reporta sin cerrarse abruptamente.

## 7. Puntos a revisar antes de entregar

- Confirmar que los enunciados/números Q1-Q5 coincidan con el listado oficial de tu CEA.
- Agregar DER y modelo relacional en `docs/` o referenciar su ubicación real.
- Configurar BD remota real y ejecutar scripts allí.
- No subir credenciales reales.
- Grabar video mostrando consultas, exportación, correo y manejo de fallos.