# users-menagement-desktop-hezagonal-ddd
Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de Usuarios, escrita en Java,  arquitectura Hexagonal y enfoque DDD, usando buenas practicas y Clean code
Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de UdeC

## CRUDL de Cliente - Agencia de Castings (CEA)

Además de los casos de uso de Usuario, el proyecto implementa el CRUDL de la entidad **CLIENTE**
del caso de estudio "Agencia de Castings", respetando la misma estructura hexagonal:

| Capa | Elementos |
|------|-----------|
| Dominio | `ClientModel`, value objects `ClientCode`, `ClientName`, `ClientPhone`, enum `ClientActivityType`, excepciones de cliente |
| Aplicación | Puertos de entrada (`CreateClientUseCase`, `GetClientByCodeUseCase`, `GetAllClientsUseCase`, `UpdateClientUseCase`, `DeleteClientUseCase`), puertos de salida y servicios |
| Infraestructura | Adaptador `ClientRepositorySqlServer` (JDBC puro, sin ORM), `ClientController` y handlers de la CLI (opciones 7 a 11) |

Consultas del caso de estudio cubiertas por el CRUDL de Cliente:

1. Listar todos los clientes registrados en el sistema (opción 7).
2. Mostrar los detalles de contacto de un cliente específico (opción 8).
3. Mostrar el tipo de actividad de un cliente específico: moda o publicidad/cine (opción 8).

## Base de datos (SQL Server)

La persistencia usa una base de datos relacional local en **Microsoft SQL Server**
(`7502523001_3_MODELOS`, intercalación `Modern_Spanish_CI_AS`). Los scripts están en `database/`:

| Script | Contenido |
|--------|-----------|
| `01_agencia_castings_backup.sql` | Respaldo de la base del caso de estudio: crea la base si no existe, las 13 tablas, sus datos, llaves, restricciones y el trigger `TRG_RESULTADOS_AUTO`. |
| `02_users_table.sql` | Tabla `users` que usan los casos de uso de Usuario (opciones 1 a 6) y un administrador inicial. Se puede ejecutar varias veces. |

Restaurar en una instancia local (autenticación de Windows):

```powershell
sqlcmd -S localhost -E -C -i database/01_agencia_castings_backup.sql
sqlcmd -S localhost -E -C -i database/02_users_table.sql
```

El script `01` está pensado para una base vacía. También se puede abrir y ejecutar completo
en SSMS o en la consola de base de datos de IntelliJ.

Usuario inicial para probar el login (opción 6): `admin@castings.local` / `Admin1234!`.
Conviene cambiar esa contraseña con la opción 4 después de la primera prueba.

### Configuración de la conexión

`src/main/resources/application.properties` trae valores de ejemplo (`db.password=the-password`).
Para ejecutar la aplicación, coloque la contraseña real del login de SQL Server solo en su copia
local y evite subirla al repositorio. Para que Git no la tome en cuenta:

```powershell
git update-index --skip-worktree src/main/resources/application.properties
```

Para volver a versionar cambios de ese archivo: `git update-index --no-skip-worktree src/main/resources/application.properties`.

Los datos `smtp.*` también son de ejemplo. Con ellos, crear o actualizar un usuario guarda el
cambio en la base, pero el correo de notificación falla y la consola muestra un error SMTP.

## Nota sobre el PR #8

El PR #8 (`feat/infrastructure-client-sqlserver-adapter`) contiene 12 archivos, por encima del
límite de 10 archivos por PR. Las ramas se crearon encadenadas (cada una sobre la anterior) y la
rama `feat/delete-client-usecase` (caso de uso Eliminar Cliente, 6 archivos) no tuvo PR propio,
por lo que sus commits se integraron junto con el adaptador SQL Server (6 archivos).

El historial conserva la separación: los commits del caso de uso de eliminar
(`feat(application): add delete client ports and command`,
`feat(application): implement delete client use case`,
`test(application): add unit tests for DeleteClientService`) son independientes de los commits
del adaptador. Se decidió no reescribir el historial de `main` para mantenerlo limpio y trazable.
