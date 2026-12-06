# Users Management Desktop — CEA «Álbum musical» (Unidad 4)

Aplicación Java de consola (arquitectura hexagonal) que, además del CRUDL de usuarios y de la entidad del CEA, ejecuta **consultas JDBC contra una base MySQL remota (Aiven)**, **exporta resultados a JSON, Excel y PDF (patrón Strategy)** y **notifica por correo (SMTP / Brevo)**.

| | |
|---|---|
| Universidad / carrera | Universidad de Cartagena — Ingeniería de Software |
| Asignatura / grupo | Desarrollo de Software — Grupo `[COMPLETAR]` |
| Estudiante | `[CÓDIGO]` — `[NOMBRE COMPLETO]` |
| Docente | `[NOMBRE DEL DOCENTE]` |
| CEA asignado | Ejercicio 13 — Álbum musical (tienda de CD) |

## 1. Arquitectura y dónde está cada cosa

```mermaid
flowchart LR
    M[Main · opción 3] --> CLI[CeaReportCli]
    CLI --> UC[CeaReportUseCase<br/>CeaReportService]
    UC -->|puerto de salida| Q[CeaQueryPort]
    Q --> JDBC[CeaAlbumMusicalJdbcAdapter<br/>JDBC + PreparedStatement]
    JDBC --> DB[(Aiven MySQL)]
    UC -->|Strategy| S[ReportExporterStrategy]
    S --> J[JsonReportExporter]
    S --> X[ExcelReportExporter]
    S --> P[PdfReportExporter]
    UC --> N[ReportNotificationService]
    N -->|puerto de salida| E[EmailSenderPort]
    E --> SMTP[JavaMailEmailSenderAdapter → Brevo]
```

| Responsabilidad | Clase (bajo `src/main/java/com/jcaa/usersmanagement/`) |
|---|---|
| Menú principal (opción 3) | `Main` |
| Menú del CEA, exportar y notificar | `infrastructure/entrypoint/desktop/cli/CeaReportCli` |
| Tabla en consola | `.../cli/io/CeaResultPrinter` |
| Puerto de entrada | `application/port/in/CeaReportUseCase` → `application/service/CeaReportService` |
| **Puerto de salida de consultas** | `application/port/out/CeaQueryPort` |
| **Adaptador JDBC** (SQL de C1–C5) | `infrastructure/adapter/persistence/repository/CeaAlbumMusicalJdbcAdapter` |
| **Contrato Strategy** | `application/port/out/ReportExporterStrategy` |
| **Estrategias** | `infrastructure/adapter/export/{Json,Excel,Pdf}ReportExporter` |
| Notificación (caso de uso) | `application/service/ReportNotificationService` |
| **Puerto de salida de correo** / adaptador SMTP | `application/port/out/EmailSenderPort` / `infrastructure/adapter/email/JavaMailEmailSenderAdapter` |
| Credenciales externas | `infrastructure/config/ExternalEnvConfig` + `CeaDependencyContainer` |
| Resultado de consulta | `domain/model/ConsultaCeaResultado` |

## 2. Consultas implementadas (5)

Los números corresponden al listado de consultas del Ejercicio 13. Todas usan `PreparedStatement` (sin ORM). Resultados esperados con los datos de `sql/02_dml_album_musical.sql`.

| Id | Enunciado original (adaptado) | Filtros | Tipo |
|---|---|---|---|
| **C1** | #5 «Encontrar todas las obras de un determinado género musical» | `genero` (contiene, sin distinguir mayúsculas) | filtro parametrizado |
| **C2** | #11 «Buscar todas las obras editadas en un año específico» | `anio` | JOIN triple (`edicion`⨝`obra`⨝`discografica`) + filtro |
| **C3** | #7 «PVP de un CD individual» y #15 «pistas de un CD» (detalle de pistas con precio) | `claveCd` | JOIN triple + filtro |
| **C4** | #15 «Número total de pistas en un CD individual» (para todos los CD, con duración total) | ninguno | **agregación** COUNT/SUM + GROUP BY |
| **C5** | #19 «Total de CD y colecciones vendidos en un período» (por obra: unidades e ingresos) | `desde`, `hasta` | **agregación** COUNT/SUM + JOIN + filtro de fechas |

### Resultados esperados

- **C1** `genero = Rock` → **7 obras**: A Night at the Opera (OB-009), Canción Animal (OB-011), Mellon Collie and the Infinite Sadness (OB-010), Siamese Dream (CD-002), Signos (OB-004), The Wall – Edición Extendida (OB-014), Un Día Normal (OB-003). Con `%` o `' OR '1'='1` → 0 filas (los valores no se concatenan al SQL).
- **C2** `anio = 2020` → **3 ediciones**: #17 The Wall / Sony Music (2020-03-10), #2 Colección Rock Alternativo 90s / Warner Music (2020-06-15), #13 Pies Descalzos / Universal Music (2020-11-20). Con `1995` → 3 filas (ids 1, 3 y 12; el 1 y el 3 son un duplicado de los datos de prueba, ver `sql/03_...`).
- **C3** `claveCd = OB-014` (no distingue mayúsculas) → **4 pistas** de «The Wall (Edición Extendida)»: 700, 720, 750 y 680 s, PVP 85 000,00. Una clave inexistente → 0 filas.
- **C4** → **17 filas** (un CD por fila). Primera: OB-014, 4 pistas, 2 850 s; segunda: OB-001 (Pies Descalzos), 3 pistas, 691 s; tercera: OB-007, 2 pistas, 613 s.
- **C5** `2025-01-01` a `2025-03-31` → **8 obras**; primera: OB-007 Cielo de Tambores, 1 transacción, 6 unidades, **252 000,00**. `2025-01-01` a `2026-12-31` → **14 obras**; primera: OB-005 Nevermind, 2 transacciones, 8 unidades, **480 000,00**.

## 3. Base de datos remota (Aiven for MySQL)

Scripts en `sql/` (ejecutar en este orden, conectado a la base de Aiven, p. ej. con DBeaver → *Execute script* `Alt+X`):

1. `sql/01_ddl_album_musical.sql` — esquema (DDL, re-ejecutable).
2. `sql/02_dml_album_musical.sql` — datos de prueba (DML).
3. `sql/03_opcional_corregir_edicion_duplicada.sql` — opcional.

DER y modelo relacional: [`docs/modelo-relacional.md`](docs/modelo-relacional.md).

## 4. Configuración (credenciales fuera del repositorio)

1. Copie `.env.example` a **`.env`** (está en `.gitignore`; nunca se sube) en la carpeta desde donde ejecuta la aplicación.
2. Complete los valores. También pueden ser **variables de entorno** (tienen prioridad sobre `.env`). Se puede indicar otra ruta con `APP_ENV_FILE`.

| Variable | Descripción | Obligatoria |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Datos del servicio MySQL de Aiven | Sí |
| `DB_SSL_MODE` | `REQUIRED` por defecto (Aiven exige TLS) | No |
| `SMTP_HOST` / `SMTP_PORT` | `smtp-relay.brevo.com` / `587` (STARTTLS) por defecto | No |
| `SMTP_USERNAME`, `SMTP_PASSWORD` | Login y clave SMTP de Brevo | Para notificar |
| `SMTP_FROM_ADDRESS`, `SMTP_FROM_NAME` | Remitente verificado en Brevo | Para notificar |
| `REPORT_NOTIFICATION_TO` | Cuenta de prueba que recibe el aviso | No (se puede escribir en consola) |
| `REPORTS_DIR` | Carpeta de salida (por defecto `./reports`) | No |

> Para el docente: el repositorio **no** incluye credenciales. Se entregan por el medio que indique la asignatura o se evidencian en el video; con un `.env` propio basta para ejecutar.

## 5. Ejecución

Requisitos: JDK 17+, Maven. Desde el IDE ejecute `Main`, o:

```bash
mvn -q compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```

Menú principal → **3. Consultas y reportes CEA Álbum Musical** → elija C1–C5 → ingrese los filtros → el resultado se muestra en tabla → exporte a JSON (1), Excel (2) o PDF (3) → opción 4 envía la notificación. Los archivos quedan en `reports/` con el nombre `<consulta>_<yyyyMMdd_HHmmss>.<ext>`.

## 6. Exportación (patrón Strategy) y correo

- `ReportExporterStrategy` define `formato()`, `extension()` y `exportar(resultado, directorio)`; `CeaReportService` actúa como contexto y elige la estrategia por formato.
- **JSON** (Gson): consulta, fecha, parámetros, total y registros. **Excel** (Apache POI): hoja `Resultado` con números reales y hoja `Metadatos`. **PDF** (OpenPDF): título, filtros y tabla.
- La notificación envía **solo**: nombre de la consulta, fecha, formato y cantidad de registros. No incluye contraseñas ni datos del reporte.

## 7. Manejo de fallos

| Situación | Comportamiento |
|---|---|
| Falta una variable de la base | Mensaje «Configuración incompleta» y vuelve al menú principal |
| Base remota caída / credenciales inválidas | `[ERROR] No se pudo consultar la base de datos remota` + causa, vuelve al menú (tiempo máximo de conexión: 10 s) |
| Entrada inválida (año, fechas, género vacío) | Mensaje y vuelve al menú |
| Falla la exportación | `[ERROR] La exportación … falló` y permanece en el menú de resultado |
| Falla el correo (SMTP) | Se muestra **por separado** `Exportación: OK` y `Notificación: FALLÓ`; el archivo se conserva y se puede reintentar |

## 8. Pruebas

`mvn test` — incluye `CeaReportServiceTest`, `ReportNotificationServiceTest`, `ExternalEnvConfigTest` y `ReportExportersTest` (JSON, Excel y PDF en carpeta temporal).

## 9. Flujo de Git

Ramas cortas por funcionalidad y Pull Requests hacia `main` en este fork (máx. 10 archivos por PR), con commits `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`.
