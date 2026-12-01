# Paso a paso: crear la base de datos y conectarla

Esta guía explica cómo crear la base de datos remota del proyecto, cargar el esquema/datos de prueba y conectar la aplicación Java de consola.

## 1. Requisitos previos

- Java 17 o superior.
- Maven (puedes usar el de IntelliJ):
  ```powershell
  & 'C:\Users\Songu\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -q -DskipTests package
  ```
- Acceso a un servicio MySQL/MariaDB compatible en la nube (Aiven, TiDB Cloud, Supabase con compatibilidad MySQL, u otro proveedor equivalente).
- Credenciales de base de datos y, si aplica, configuración SSL del proveedor.

## 2. Crear el servicio de base de datos

1. Ingresa al proveedor elegido (Aiven, TiDB Cloud, Supabase, etc.).
2. Crea un servicio/base de datos MySQL.
3. Anota los datos de conexión:
   - `host`
   - `port`
   - `database name`
   - `username`
   - `password`
4. Si el proveedor exige SSL/CA, descarga el certificado o revisa los parámetros SSL requeridos.
5. En el firewall/reglas de acceso del proveedor, permite la IP desde la que ejecutarás la aplicación.

> Importante: usa credenciales de prueba para el examen. No las publiques en GitHub.

## 3. Ejecutar los scripts SQL

Los scripts están en:

- `src/main/resources/schema.sql`: DDL (crea tablas `users`, `ninos`, `seguimientos`).
- `src/main/resources/data.sql`: DML (datos de prueba para consultas CEA).

### Orden de ejecución

1. Ejecuta primero `schema.sql`.
2. Ejecuta después `data.sql`.

### Opción A: consola MySQL

```bash
mysql -h <HOST> -P <PORT> -u <USER> -p <DATABASE> < src/main/resources/schema.sql
mysql -h <HOST> -P <PORT> -u <USER> -p <DATABASE> < src/main/resources/data.sql
```

### Opción B: cliente gráfico

Puedes usar DBeaver, MySQL Workbench, HeidiSQL o el editor SQL del proveedor:

1. Abre una conexión con los datos del servicio remoto.
2. Copia/ejecuta el contenido de `schema.sql`.
3. Copia/ejecuta el contenido de `data.sql`.

## 4. Verificar que la BD quedó creada

Ejecuta estas consultas de verificación:

```sql
USE crud_usuarios;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM ninos;
SELECT COUNT(*) FROM seguimientos;
```

Resultado esperado con los datos de prueba incluidos:

- `users`: al menos 1 registro.
- `ninos`: 5 registros.
- `seguimientos`: 7 registros.

## 5. Configurar la conexión en la aplicación

Edita `src/main/resources/application.properties`:

```properties
db.host=tu-host
db.port=tu-puerto
db.name=crud_usuarios
db.username=tu-usuario
db.password=tu-password
```

### Seguridad

- No subas credenciales reales al repositorio.
- No incluyas contraseñas en capturas, PDF, reportes o correos.
- Si necesitas compartir configuración, usa valores de ejemplo.

## 6. Configurar SMTP para la notificación

La opción de notificación usa el adaptador JavaMail existente. Configura:

```properties
smtp.host=smtp-relay.brevo.com
smtp.port=587
smtp.username=tu-usuario-smtp
smtp.password=tu-clave-smtp
smtp.from.address=correo-verificado@dominio.com
smtp.from.name=Gestion de Usuarios
```

Puedes usar Brevo u otro proveedor SMTP compatible. En Brevo, usa la clave SMTP/API SMTP, no la contraseña normal de la cuenta.

## 7. Nota sobre SSL/JDBC

La fábrica de conexión actual está en:

- `src/main/java/com/jcaa/usersmanagement/infrastructure/adapter/persistence/config/DatabaseConfig.java`

Construye la URL JDBC así:

```text
jdbc:mysql://<host>:<port>/<db>?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```

Algunos proveedores remotos exigen SSL. Si la conexión falla por SSL:

1. Revisa la documentación JDBC del proveedor.
2. Ajusta la URL JDBC en `DatabaseConfig.java` para incluir los parámetros SSL requeridos.
3. No pongas certificados o secretos dentro del repo si el proveedor pide archivos sensibles; documenta su ubicación local.

## 8. Ejecutar la aplicación

Compilar:

```powershell
& 'C:\Users\Songu\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -q -DskipTests package
```

Ejecutar desde IDE:

- Clase principal: `com.jcaa.usersmanagement.Main`

Ejecutar con Maven (si tienes plugin exec configurado en tu entorno):

```powershell
& 'C:\Users\Songu\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd' -q exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```

## 9. Probar la conexión desde el menú

1. Inicia la app.
2. Entra a `12. CEA reports (queries/export/email)`.
3. Ejecuta Q1 (`Active children`).
4. Si hay datos, la conexión a BD funciona.
5. Prueba exportar a JSON/XLSX/PDF.
6. Prueba enviar notificación a un correo de prueba.

## 10. Problemas comunes

| Problema | Causa probable | Solución |
|---|---|---|
| `Could not establish database connection` | Host/puerto/credenciales/firewall | Verifica datos, IP permitida y que el servicio esté activo |
| Error SSL/TLS | El proveedor exige SSL | Ajusta parámetros JDBC en `DatabaseConfig` según proveedor |
| `Table doesn't exist` | No se ejecutó `schema.sql` | Ejecuta `schema.sql` y luego `data.sql` |
| Consultas vacías | No se ejecutó `data.sql` | Carga los datos de prueba |
| Falla correo | SMTP mal configurado | Revisa host, puerto, usuario, clave SMTP y remitente verificado |
| Exporta pero no envía correo | Falla SMTP | El archivo se conserva; revisa el mensaje de error de notificación |
