# users-menagement-desktop-hezagonal-ddd

Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de
Usuarios, escrita en Java, arquitectura Hexagonal y enfoque DDD, usando
buenas prácticas y Clean Code.

Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de
UdeC.

------------------------------------------------------------------------

## Consultas SQL del proyecto Álbum Musical

El proyecto incorpora consultas SQL ejecutadas mediante JDBC sobre una
base de datos MySQL alojada en Aiven. Estas consultas permiten recuperar
información relacionada con artistas, obras, géneros musicales,
ediciones, CD y colecciones.

### Consulta 1. Buscar todas las obras de un artista

**Descripción:**

Permite consultar todas las obras musicales asociadas a un artista
específico, utilizando su nombre como criterio de búsqueda.

**Objetivo:**

Obtener el listado de obras registradas para un artista en la base de
datos Álbum Musical.

**Tablas relacionadas:**

-   `artistas`: contiene la información de los artistas.
-   `participa_en`: relaciona los artistas con las obras musicales.
-   `obra`: contiene la información de las obras.

**Parámetro de búsqueda:**

-   `nombreArtista`: nombre del artista que se desea consultar.

**Consulta SQL:**

``` sql
SELECT
    a.id_artista,
    a.nombre AS artista,
    o.clave_obra,
    o.nombre AS obra
FROM artistas a
INNER JOIN participa_en p
    ON a.id_artista = p.id_artista
INNER JOIN obra o
    ON p.clave_obra = o.clave_obra
WHERE a.nombre = ?
ORDER BY o.nombre;
```

El signo `?` representa un parámetro que se establece mediante
`PreparedStatement`, evitando concatenar directamente el valor ingresado
por el usuario en la sentencia SQL.

**Ejemplo de ejecución:**

``` text
Ingrese el nombre del artista: Shakira
```

**Resultado esperado:**

  Artista   Código de obra   Obra
  --------- ---------------- ----------------
  Shakira   OBR001           Pies Descalzos
  Shakira   OBR002           Fijación Oral

**Implementación:**

La consulta se desarrolla siguiendo la arquitectura hexagonal del
proyecto:

-   `GetObrasByArtistaUseCase`: define el caso de uso.
-   `GetObrasByArtistaPort`: define el puerto de salida.
-   `GetObrasByArtistaService`: implementa la lógica del caso de uso.
-   `AlbumMusicalQueryRepositoryMySQL`: ejecuta la consulta SQL mediante
    JDBC.
-   `FindObrasByArtistaHandler`: permite ingresar el nombre del artista
    desde la interfaz de consola.

La consulta se encuentra integrada en el menú principal como opción
número 12.

------------------------------------------------------------------------

### Consulta 2. Buscar todas las obras de un género musical

**Descripción:**

Permite consultar todas las obras musicales que pertenecen a un género
específico, utilizando el nombre del género como criterio de búsqueda.

**Objetivo:**

Obtener el listado de obras registradas en la base de datos Álbum
Musical que corresponden al género musical seleccionado.

**Tablas relacionadas:**

-   `generos`: contiene la información de los géneros musicales.
-   `obra_genero`: relaciona los géneros con las obras musicales.
-   `obra`: contiene la información de las obras.

**Parámetro de búsqueda:**

-   `nombreGenero`: nombre del género musical que se desea consultar.

**Consulta SQL:**

``` sql
SELECT
    g.id_genero,
    g.nombre AS genero,
    o.clave_obra,
    o.nombre AS obra
FROM generos g
INNER JOIN obra_genero og
    ON g.id_genero = og.id_genero
INNER JOIN obra o
    ON og.clave_obra = o.clave_obra
WHERE g.nombre = ?
ORDER BY o.nombre;
```

El signo `?` representa el parámetro que se establece mediante
`PreparedStatement`, evitando concatenar directamente el valor ingresado
por el usuario en la sentencia SQL.

**Ejemplo de ejecución:**

``` text
Ingrese el nombre del género musical: Rock
```

**Resultado esperado:**

  Género   Obra
  -------- --------
  Rock     Signos

**Implementación:**

La consulta se desarrolla siguiendo la arquitectura hexagonal del
proyecto:

-   `GetObrasByGeneroUseCase`: define el caso de uso.
-   `GetObrasByGeneroPort`: define el puerto de salida.
-   `GetObrasByGeneroService`: implementa la lógica del caso de uso.
-   `AlbumMusicalQueryRepositoryMySQL`: ejecuta la consulta SQL mediante
    JDBC.
-   `FindObrasByGeneroHandler`: permite ingresar el nombre del género
    musical desde la interfaz de consola.

## La consulta se encuentra integrada en el menú principal como opción número 13.

### Consulta 3. Buscar todas las obras editadas en un año específico

**Descripción:**

Permite consultar las obras musicales que tienen una edición registrada
en un año determinado, utilizando el año como criterio de búsqueda.

**Objetivo:**

Obtener el listado de obras editadas durante el año indicado, junto con
la fecha de edición y el nombre de la compañía discográfica.

**Tablas relacionadas:**

-   `ediciones`: contiene la información de las ediciones, incluyendo su
    fecha y compañía discográfica.
-   `obra`: contiene la información de las obras musicales.

**Parámetro de búsqueda:**

-   `anio`: año de edición que se desea consultar.

**Consulta SQL:**

``` sql
SELECT
    e.id_edicion,
    e.fecha_edicion,
    o.clave_obra,
    o.nombre AS obra,
    e.nombre_compania AS compania_discografica
FROM ediciones e
INNER JOIN obra o
    ON e.clave_obra = o.clave_obra
WHERE YEAR(e.fecha_edicion) = ?
ORDER BY o.nombre;
```

El signo `?` representa el parámetro que se establece mediante
`PreparedStatement`. De esta manera, el año ingresado por el usuario se
envía como parámetro y no se concatena directamente en la sentencia SQL.

**Ejemplo de ejecución:**

``` text
Ingrese el año de edición: 1995
```

**Resultado esperado:**

  --------------------------------------------------------------------------
  ID edición     Fecha de       Código de obra Obra           Compañía
                 edición                                      discográfica
  -------------- -------------- -------------- -------------- --------------
  Según el       Fecha          OBR001         Pies Descalzos Sony Music
  registro       registrada en                                
                 la base de                                   
                 datos                                        

  --------------------------------------------------------------------------

El resultado depende de los registros existentes en la base de datos de
Aiven. En el conjunto de datos de prueba, la búsqueda del año 1995
devuelve la obra `Pies Descalzos`, asociada a Sony Music.

**Implementación:**

La consulta se desarrolla siguiendo la arquitectura hexagonal del
proyecto:

-   `GetObrasByAnioUseCase`: define el caso de uso.
-   `GetObrasByAnioPort`: define el puerto de salida.
-   `GetObrasByAnioService`: implementa la lógica del caso de uso.
-   `AlbumMusicalQueryRepositoryMySQL`: ejecuta la consulta SQL mediante
    JDBC.
-   `FindObrasByAnioHandler`: permite ingresar el año de edición desde
    la interfaz de consola.

La consulta se encuentra integrada en el menú principal como opción
número 14.


------------------------------------------------------------------------

### Consulta 4. Consultar los detalles de una colección, los CD que la componen y su precio total

**Descripción:**

Permite consultar la información de una colección específica, mostrando su número, el promotor, los CD que la componen, las obras asociadas a cada CD y el precio individual de cada uno. También calcula el precio total de la colección.

**Objetivo:**

Obtener el detalle de los CD que pertenecen a una colección y conocer el valor total de todos sus CD.

**Tablas relacionadas:**

- `colecciones`: contiene la información de las colecciones, como su número y promotor.
- `compuesta_por`: relaciona las colecciones con los CD que las integran.
- `cds`: contiene la información de cada CD, incluyendo su precio de venta.
- `obra`: contiene los nombres de las obras musicales asociadas a los CD.

**Parámetro de búsqueda:**

- `numeroColeccion`: número de la colección que se desea consultar.

**Consulta SQL:**

```sql
SELECT
    c.numero_coleccion,
    c.promotor,
    cd.numero_cd,
    o.nombre AS obra,
    cd.pvp AS precio_cd,
    SUM(cd.pvp) OVER (
        PARTITION BY c.numero_coleccion
    ) AS precio_total_coleccion
FROM colecciones c
INNER JOIN compuesta_por cp
    ON c.numero_coleccion = cp.clave_coleccion
INNER JOIN cds cd
    ON cp.clave_cd = cd.numero_cd
INNER JOIN obra o
    ON cd.clave_obra = o.clave_obra
WHERE c.numero_coleccion = ?
ORDER BY cd.numero_cd;
```

El signo `?` representa el número de colección que se envía como parámetro mediante `PreparedStatement`. La función de ventana `SUM() OVER (PARTITION BY ...)` calcula el precio total de los CD de la colección sin agrupar ni perder el detalle individual de cada CD.

**Ejemplo de ejecución:**

```text
Ingrese el número de la colección: 201
```

**Resultado esperado:**

Para la colección 201, el conjunto de datos de prueba devuelve el CD 101, asociado a la obra `Pies Descalzos`, con un precio de 35000. El precio total de la colección es 35000.

| Número de colección | Promotor | Número de CD | Obra | Precio del CD | Precio total |
|---:|---|---:|---|---:|---:|
| 201 | Según registro de la colección | 101 | Pies Descalzos | 35000 | 35000 |

Los valores mostrados corresponden a los registros de prueba disponibles en la base de datos de Aiven.

**Implementación:**

La consulta se desarrolla siguiendo la arquitectura hexagonal del proyecto:

- `GetDetalleColeccionUseCase`: define el caso de uso y el resultado que se devuelve.
- `GetDetalleColeccionPort`: define el puerto de salida para consultar el detalle de la colección.
- `GetDetalleColeccionService`: implementa la lógica del caso de uso.
- `AlbumMusicalQueryRepositoryMySQL`: ejecuta la consulta SQL mediante JDBC y `PreparedStatement`.
- `FindDetalleColeccionHandler`: solicita el número de colección y presenta los resultados en la interfaz de consola.

La consulta se encuentra integrada en el menú principal como opción número 15.


------------------------------------------------------------------------

### Consulta 5. Consultar la cantidad total de CD y colecciones en existencia

**Descripción:**

Permite conocer la cantidad total de CD y colecciones que se encuentran registradas en existencia en la base de datos Álbum Musical.

**Objetivo:**

Obtener el total de unidades disponibles de CD y de colecciones, consultando los valores almacenados en las tablas correspondientes.

**Tablas relacionadas:**

- `cds`: contiene los CD registrados y su cantidad en existencia.
- `colecciones`: contiene las colecciones registradas y su cantidad en existencia.

**Parámetros de búsqueda:**

Esta consulta no requiere parámetros, ya que calcula las cantidades generales de todos los registros de ambas tablas.

**Consulta SQL:**

```sql
SELECT
    'CD' AS tipo_producto,
    SUM(existencias) AS cantidad_total
FROM cds

UNION ALL

SELECT
    'Colecciones',
    SUM(existencias)
FROM colecciones;
```

La función `SUM(existencias)` suma las cantidades registradas en la columna `existencias` de cada tabla. La instrucción `UNION ALL` combina ambos resultados en una sola respuesta, conservando una fila para los CD y otra para las colecciones.

**Ejemplo de ejecución:**

```text
Seleccionar la opción 16: Find total stock
```

**Resultado esperado:**

De acuerdo con los datos de prueba validados en la base de datos de Aiven, la consulta devuelve las siguientes cantidades:

| Tipo de producto | Cantidad total |
|---|---:|
| CD | 65 |
| Colecciones | 18 |

Estos valores corresponden a los registros de prueba existentes en la base de datos y pueden variar si se modifican las cantidades almacenadas.

**Implementación:**

La consulta se desarrolla siguiendo la arquitectura hexagonal del proyecto:

- `GetTotalExistenciasUseCase`: define el caso de uso y el resultado de la consulta.
- `GetTotalExistenciasPort`: define el puerto de salida para recuperar las cantidades totales.
- `GetTotalExistenciasService`: implementa la lógica del caso de uso.
- `AlbumMusicalQueryRepositoryMySQL`: ejecuta la consulta SQL mediante JDBC.
- `FindTotalExistenciasHandler`: solicita la ejecución del caso de uso y presenta las cantidades en la interfaz de consola.

La consulta se encuentra integrada en el menú principal como opción número 16.

------------------------------------------------------------------------

## Exportación de reportes

La aplicación permite exportar los resultados de cualquiera de las cinco
consultas del proyecto Álbum Musical. Después de ejecutar una consulta, la
interfaz de consola pregunta si se desea generar un archivo con los
resultados.

Los formatos disponibles son:

- **JSON (`.json`)**: almacena los datos en una estructura JSON.
- **Excel (`.xlsx`)**: organiza los resultados en una hoja de cálculo.
- **PDF (`.pdf`)**: genera un documento con los resultados de la consulta.

La exportación se implementa mediante el patrón **Strategy**. Para ello,
se utiliza el contrato `ReportExporterPort`, que define la operación común
de exportación. Cada formato cuenta con su propio adaptador:

- `JsonReportExporterAdapter`
- `ExcelReportExporterAdapter`
- `PdfReportExporterAdapter`

El servicio `ExportReportService` recibe los exportadores disponibles y
selecciona el que corresponde al formato elegido. Los datos del reporte se
representan mediante `ReportData`, que contiene el título, los encabezados
y las filas del resultado.

**Flujo general:** el handler ejecuta el caso de uso y obtiene los
resultados; después se construye el objeto `ReportData`; finalmente,
`ReportExportPrompt` pregunta si se desea exportar y solicita el formato y
la ruta donde se guardará el archivo.

## Notificaciones de reportes por correo electrónico

Después de exportar un reporte, la aplicación ofrece la opción de enviar
una notificación por correo electrónico. El usuario puede indicar el
nombre y la dirección de correo del destinatario.

El correo informa los siguientes datos:

- Nombre de la consulta ejecutada.
- Fecha y hora de generación del reporte.
- Formato de exportación seleccionado.
- Cantidad de registros incluidos en el reporte.

La funcionalidad se implementa con `ReportNotificationService`, que utiliza
el puerto de salida `EmailSenderPort`. El envío se realiza mediante el
adaptador `JavaMailEmailSenderAdapter`, configurado para trabajar con un
proveedor SMTP externo como Brevo.

Si ocurre un error al enviar el correo, la aplicación informa que la
notificación no pudo enviarse, pero conserva el archivo que ya se exportó.
De esta manera, el resultado de la exportación se comunica por separado
del estado del envío del correo.

## Configuración del proyecto

### Requisitos

- Java JDK 17.
- Apache Maven.
- Acceso a la base de datos MySQL remota de Aiven.
- Una cuenta de un proveedor SMTP, por ejemplo Brevo, con un remitente
  verificado y credenciales SMTP habilitadas.

### Variables de entorno para la base de datos

La conexión a Aiven se configura mediante estas variables:

| Variable | Descripción |
|---|---|
| `DB_HOST` | Host del servicio MySQL de Aiven. |
| `DB_PORT` | Puerto del servicio MySQL. |
| `DB_NAME` | Nombre de la base de datos. |
| `DB_USERNAME` | Usuario de conexión. |
| `DB_PASSWORD` | Contraseña de la base de datos. |

### Variables de entorno para el correo

La configuración SMTP se realiza mediante las siguientes variables:

| Variable | Descripción |
|---|---|
| `SMTP_HOST` | Servidor SMTP del proveedor. Para Brevo: `smtp-relay.brevo.com`. |
| `SMTP_PORT` | Puerto SMTP. Para conexión con STARTTLS: `587`. |
| `SMTP_USERNAME` | Login SMTP proporcionado por Brevo. |
| `SMTP_PASSWORD` | Clave SMTP generada en Brevo. No es la contraseña de acceso a la cuenta ni la clave API. |
| `SMTP_FROM_ADDRESS` | Dirección de correo verificada que aparecerá como remitente. |
| `SMTP_FROM_NAME` | Nombre que se mostrará como remitente. |

**Seguridad:** las credenciales deben configurarse como variables de
en entorno en el equipo donde se ejecuta la aplicación. No se deben escribir
contraseñas reales en `application.properties`, en el código fuente ni en
los archivos que se suben al repositorio. El archivo de propiedades del
proyecto contiene valores de referencia y no debe contener credenciales
personales.

### Ejemplo de configuración en Windows PowerShell

Los siguientes comandos muestran cómo establecer las variables en la
sesión actual de PowerShell. Reemplaza los valores de ejemplo por los
datos de tu propio servicio y no compartas las contraseñas.

```powershell
$env:DB_HOST = "HOST_DE_AIVEN"
$env:DB_PORT = "PUERTO_DE_AIVEN"
$env:DB_NAME = "NOMBRE_BASE_DATOS"
$env:DB_USERNAME = "USUARIO_AIVEN"
$secure = Read-Host "Contraseña de Aiven" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password

$env:SMTP_HOST = "smtp-relay.brevo.com"
$env:SMTP_PORT = "587"
$env:SMTP_USERNAME = "LOGIN_SMTP_DE_BREVO"
$secure = Read-Host "Clave SMTP de Brevo" -AsSecureString
$env:SMTP_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
$env:SMTP_FROM_ADDRESS = "REMITENTE_VERIFICADO"
$env:SMTP_FROM_NAME = "Notificaciones de Reportes"
```

Estas variables permanecen disponibles en esa ventana de PowerShell.
Si se abre otra terminal, deben configurarse nuevamente o establecerse
mediante el mecanismo seguro de variables de entorno del sistema.

## Ejecución de la aplicación

Desde la carpeta raíz del proyecto, se puede compilar con Maven:

```powershell
mvn clean compile
```

Para iniciar la aplicación desde Maven:

```powershell
mvn exec:java
```

La aplicación presenta el menú de consola. Desde allí se pueden ejecutar
las operaciones existentes de gestión de usuarios y las cinco consultas
del proyecto Álbum Musical. Al finalizar una consulta, se puede elegir si
se desea exportar el resultado y, posteriormente, si se quiere enviar la
notificación por correo.

## Scripts y modelo de datos

En la raíz del repositorio se incluyen los scripts SQL utilizados para
crear la estructura de la base de datos y cargar los datos de prueba:

- `Script_album_musical_mysql.sql`: contiene las instrucciones DDL para
definir la estructura de la base de datos.
- `inserciones_album_musical_aiven.sql`: contiene las instrucciones DML
para insertar los registros de prueba en Aiven.

El DER y el modelo relacional deben mantenerse coherentes con las tablas,
relaciones y consultas implementadas. Consulta los archivos de diagramas
incluidos en el repositorio para revisar el diseño de la base de datos.

