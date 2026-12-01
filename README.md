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
