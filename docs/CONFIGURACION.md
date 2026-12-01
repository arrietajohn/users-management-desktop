# Configuración de ejecución (sin secretos)

## Base de datos remota
Configurar `src/main/resources/application.properties` antes de ejecutar:
- `db.host`, `db.port`, `db.name`, `db.username`, `db.password`

## SMTP (Brevo u otro)
- `smtp.host`, `smtp.port`, `smtp.username`, `smtp.password`, `smtp.from.address`, `smtp.from.name`

## Pasos
1. Ejecutar `src/main/resources/schema.sql` y `src/main/resources/data.sql` en la BD remota.
2. Configurar credenciales fuera del repo.
3. Compilar: `mvn -q -DskipTests package`
4. Ejecutar: `mvn -q exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main`

## Seguridad y fallos
- No subir contraseñas reales ni incluirlas en reportes/correos.
- Si falla la BD remota, la app muestra el error y vuelve al menú.
- Si falla el correo, se conserva el archivo exportado y se informa por separado.
