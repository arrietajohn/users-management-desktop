# users-management-desktop + CEA 23 (Procesos Políticos)

Aplicación Java de consola con arquitectura hexagonal (proyecto base del curso de Desarrollo de Software, Universidad de Cartagena). Además de los casos de uso de `User`, en la **Unidad 4 - Examen final** se agregó:

- 5 consultas del **CEA 23 - Procesos Políticos** contra una base MySQL **remota**, con JDBC y `PreparedStatement` (sin ORM).
- Exportación del resultado a **JSON, Excel (.xlsx) y PDF** con el patrón **Strategy**.
- **Notificación por correo** (SMTP, Brevo) con el nombre de la consulta, la fecha, el formato y la cantidad de registros.
- Manejo de fallos: si la base no responde se informa y se vuelve al menú; si falla el correo, el archivo se conserva y se muestran por separado los dos estados.

Estudiante: Santiago Oviedo Vargas - Código 7502613005. Docente: John Carlos Arrieta Arrieta.

## 1. Consultas implementadas (menú `[7]`)

Datos de prueba: `db/dml/02_datos_prueba_elecciones.sql`. Los filtros se escriben en la consola y viajan como parámetros del `PreparedStatement`.

| Menú | Consulta del CEA (número y enunciado original) | Filtro que recibe | Tipo | Resultado esperado con los datos de prueba |
|---|---|---|---|---|
| 1 | **2.** Consultar la cantidad de votantes por mesa en una comuna específica | Comuna (texto). Ej.: `Talcahuano` | Filtro parametrizado + cruce `mesa`-`local_votacion`-`comuna` | 5 mesas. Ej.: Liceo Comercial de Talcahuano, mesa 32: 319 registrados, 274 votaron |
| 2 | **7.** Listar los vocales de mesa en un local de votación determinado | Local (texto). Ej.: `Escuela Lautaro` | Filtro parametrizado + cruce `vocal`-`mesa`-`local_votacion` | 6 vocales (mesas 21 y 22), el presidente primero en cada mesa |
| 3 | **8.** Obtener el porcentaje de participación electoral por comuna | Sin filtro | Agregación (`SUM`, `GROUP BY`) | 4 comunas. Chiguayante 71.81 %, Talcahuano 70.31 %, Concepción 65.87 %, San Pedro de la Paz 64.68 % |
| 4 | **9.** Mostrar los resultados del escrutinio de votos en una mesa específica | Id de la mesa (entero > 0). Ej.: `1` | Filtro numérico + cruce `escrutinio`-`candidato`-`partido` + `UNION ALL` | 7 filas: 5 candidatos + nulos (10) + blancos (9); los porcentajes suman 100 |
| 5 | **12.** Obtener el número de votos recibidos por cada candidato en una comuna específica | Comuna (texto). Ej.: `Concepción` o `Concepcion` | Agregación (`SUM ... GROUP BY candidato`) + cruce de 4 tablas | 5 candidatos. Gana Carolina Paz Fuentes Morales (FSP) con 377 votos |

La intercalación `utf8mb4_0900_ai_ci` no distingue tildes ni mayúsculas, por eso `Concepcion` y `concepción` dan el mismo resultado.

## 2. Base de datos

| Archivo | Contenido |
|---|---|
| `db/ddl/01_esquema_elecciones.sql` | DDL: 10 tablas del CEA, trigger de la regla de apoderados (máximo 2 mesas del mismo local) y tabla `users` del proyecto base |
| `db/dml/02_datos_prueba_elecciones.sql` | DML: 4 comunas, 5 partidos, 17 candidatos, 8 locales, 20 mesas (3 sin escrutar), 60 vocales, 19 apoderados, 73 registros de escrutinio, 15 transmisiones |
| `docs/DER.md` | Diagrama entidad-relación (Mermaid) y reglas del modelo |
| `docs/modelo_relacional.png` | Modelo relacional (tablas, PK, FK y cardinalidades) |

Los dos modelos y los scripts corresponden al mismo esquema.

**Migración al servicio remoto (Aiven for MySQL):** crear el servicio y la base `elecciones_alcalde` desde el panel y luego ejecutar:

```bash
mysql -h <host> -P <puerto> -u avnadmin -p --ssl-mode=REQUIRED elecciones_alcalde < db/ddl/01_esquema_elecciones.sql
mysql -h <host> -P <puerto> -u avnadmin -p --ssl-mode=REQUIRED elecciones_alcalde < db/dml/02_datos_prueba_elecciones.sql
```

> Nota: TiDB Cloud no soporta triggers. Si se usa TiDB, el trigger se omite y la regla queda solo en los datos.

## 3. Configuración (credenciales fuera del repositorio)

`src/main/resources/application.properties` solo tiene valores de ejemplo. Los datos reales se ponen en **`config.local.properties`** (raíz del proyecto, ignorado por git) copiando `config.local.properties.example`, o con variables de entorno `APP_<CLAVE>` (por ejemplo `APP_DB_PASSWORD`, `APP_SMTP_PASSWORD`). Prioridad: variables de entorno > archivo local > application.properties.

| Parámetro | Para qué sirve |
|---|---|
| `db.host`, `db.port`, `db.name`, `db.username`, `db.password` | Conexión a la base remota |
| `db.ssl.mode` | `REQUIRED` para el servicio remoto (exige SSL); `DISABLED` para MySQL local |
| `db.connect.timeout.ms` | Tiempo máximo para conectar; pasado ese tiempo se informa el fallo y se vuelve al menú |
| `smtp.host`, `smtp.port`, `smtp.username`, `smtp.password` | Servidor SMTP (Brevo: `smtp-relay.brevo.com`, puerto 587) |
| `smtp.from.address`, `smtp.from.name` | Remitente (debe estar verificado en Brevo) |
| `report.output.dir` | Carpeta donde quedan los archivos exportados (por defecto `reportes/`) |
| `report.notify.to`, `report.notify.name` | Cuenta de prueba que recibe la notificación |

Los correos y los reportes no incluyen contraseñas.

## 4. Ejecución

Requisitos: Java 17+ y Maven.

```bash
mvn clean test          # 222 pruebas
ejecutar.bat            # Windows: compila y abre el menu con UTF-8
```

o manualmente: `mvn -q compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main`.

En el menú principal elegir `[7] Consultas del CEA 23`, escoger la consulta, escribir el filtro, revisar la tabla, elegir el formato (`[4]` exporta a los tres) y responder `s` para enviar la notificación.

## 5. Arquitectura del flujo de una consulta

```
Menu (UserManagementCli) -> CeaReportsHandler -> ReportController
   -> RunCeaQueryUseCase (puerto de entrada) -> RunCeaQueryService
   -> CeaQueryPort (puerto de salida) -> CeaQueryRepositoryMySQL (adaptador JDBC, PreparedStatement)
        -> ConnectionProvider / DriverManagerConnectionProvider (conexion por consulta con timeout)
```

- **Strategy (exportación):** contrato `application/port/out/ReportExporterPort`; contexto `application/service/ExportReportService`; estrategias `infrastructure/adapter/export/JsonReportExporter`, `ExcelReportExporter` y `PdfReportExporter`.
- **Correo:** `application/service/ReportNotificationService` usa el puerto `EmailSenderPort`, implementado por el adaptador SMTP `infrastructure/adapter/email/JavaMailEmailSenderAdapter`. Plantilla: `src/main/resources/templates/report-generated.html`.
- **Fallos:** `ReportDataUnavailableException` (base caída), `ReportExportException` (archivo) y `EmailSenderException` (correo) se muestran por separado en `CeaReportsHandler`.

## 6. Ramas y Pull Requests

| Rama | Contenido |
|---|---|
| `feature/cea-database-scripts` | DDL, DML, DER y modelo relacional |
| `feature/external-config` | Credenciales fuera del repo, SSL para la base remota |
| `feature/cea-queries-application` | Caso de uso, puerto de salida y modelo de resultado |
| `feature/cea-queries-jdbc-adapter` | Adaptador JDBC con `PreparedStatement` y timeout |
| `feature/report-export-strategy` | Contrato Strategy y servicio de contexto |
| `feature/report-exporters-json-excel-pdf` | Estrategias JSON, Excel y PDF |
| `feature/report-email-notification` | Notificación del reporte por SMTP |
| `feature/cli-cea-reports-menu` | Submenú de consola y cableado en `DependencyContainer` |
| `docs/readme-cea-reports` | Este README y el script de ejecución |
