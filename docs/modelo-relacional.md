# Modelo relacional y DER — CEA "Álbum musical" (Ejercicio 13)

Este documento coincide con `sql/01_ddl_album_musical.sql` (verificado: el DDL + DML recrean un esquema y unos datos idénticos al volcado original).

## Diagrama entidad-relación (DER)

```mermaid
erDiagram
    DISCOGRAFICA ||--o{ OBRA : "tiene los derechos de"
    DISCOGRAFICA ||--o{ EDICION : "edita"
    OBRA ||--o{ EDICION : "se edita en"
    OBRA ||--o| CD_INDIVIDUAL : "es un"
    OBRA ||--o{ COLECCION : "integra"
    CD_INDIVIDUAL ||--o{ PISTA : "contiene"
    OBRA ||--o{ REG_VENTA : "se vende en"

    DISCOGRAFICA {
        varchar nombre PK
        varchar pais_sede_cent
        varchar calle
        varchar codigo_postal
        varchar numero
    }
    ARTISTA {
        varchar nombre PK
        varchar pais_origen
        varchar genero_musical
        varchar tipo_artista
        int num_integrantes
        text nombres_integrantes
    }
    OBRA {
        varchar clave PK
        varchar nombre
        varchar genero
        varchar FK_id_comp_derechos FK
    }
    CD_INDIVIDUAL {
        varchar clave_unica PK, FK
        decimal pvp
        int stock
        int stock_min
    }
    COLECCION {
        varchar promotor PK
        varchar clave_unica PK, FK
        decimal pvp
        int stock
        int stock_min
    }
    EDICION {
        int id_edicion PK
        varchar FK_clave_obra FK
        varchar FK_nombre_comp FK
        date fecha_edicion
    }
    PISTA {
        varchar FK_clave_cd PK, FK
        int num_pista PK
        varchar titulo
        int duracion
    }
    REG_VENTA {
        int id_venta PK
        varchar clave_obra PK, FK
        datetime fecha
        int cantidad
        decimal precio_venta
    }
```

## Modelo relacional

```
DISCOGRAFICA (nombre, pais_sede_cent, calle, codigo_postal, numero)
ARTISTA      (nombre, pais_origen, genero_musical, tipo_artista, num_integrantes, nombres_integrantes)
OBRA         (clave, nombre, genero, FK_id_comp_derechos → DISCOGRAFICA.nombre)
CD_INDIVIDUAL(clave_unica → OBRA.clave, pvp, stock, stock_min)
COLECCION    (promotor, clave_unica → OBRA.clave, pvp, stock, stock_min)
EDICION      (id_edicion, FK_clave_obra → OBRA.clave, FK_nombre_comp → DISCOGRAFICA.nombre, fecha_edicion)
PISTA        (FK_clave_cd → CD_INDIVIDUAL.clave_unica, num_pista, titulo, duracion)   -- duracion en segundos
REG_VENTA    (id_venta, clave_obra → OBRA.clave, fecha, cantidad, precio_venta)
```

Claves primarias: `nombre`, `nombre`, `clave`, `clave_unica`, `(promotor, clave_unica)`, `id_edicion`, `(FK_clave_cd, num_pista)`, `(id_venta, clave_obra)`.

### Acciones referenciales

| FK | ON DELETE | ON UPDATE |
|---|---|---|
| obra.FK_id_comp_derechos → discografica | RESTRICT | CASCADE |
| edicion.FK_nombre_comp → discografica | RESTRICT | CASCADE |
| edicion.FK_clave_obra → obra | CASCADE | CASCADE |
| cd_individual.clave_unica → obra | CASCADE | CASCADE |
| coleccion.clave_unica → obra | CASCADE | CASCADE |
| pista.FK_clave_cd → cd_individual | CASCADE | CASCADE |
| reg_venta.clave_obra → obra | RESTRICT | CASCADE |

## Tablas usadas por cada consulta implementada

| Consulta | Tablas |
|---|---|
| C1 Obras por género | `obra` |
| C2 Ediciones por año | `edicion` ⨝ `obra` ⨝ `discografica` |
| C3 Pistas de un CD | `pista` ⨝ `cd_individual` ⨝ `obra` |
| C4 Resumen de pistas por CD | `cd_individual` ⨝ `obra` ⟕ `pista` (COUNT/SUM) |
| C5 Ventas por período | `reg_venta` ⨝ `obra` (COUNT/SUM) |

## Observaciones del esquema (para ser consistente con el DER entregado)

- `artista` **no tiene claves foráneas**: en este esquema no se puede relacionar un artista con sus obras. Las consultas implementadas no lo necesitan; si su DER original muestra una relación artista–obra, ajústelo (o agregue la tabla intermedia al DDL) para que modelo, DER y script coincidan.
- `coleccion` solo referencia a `obra`; el esquema no registra qué CD componen cada colección.
- `edicion` contiene un duplicado en los datos de prueba (ids 1 y 3). Ver `sql/03_opcional_corregir_edicion_duplicada.sql`.
