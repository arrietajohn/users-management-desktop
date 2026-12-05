# DER y modelo relacional - CEA Ejercicio 23 (Procesos Políticos)

## Diagrama entidad-relación

```mermaid
erDiagram
    COMUNA ||--o{ LOCAL_VOTACION : "tiene"
    COMUNA ||--o{ CANDIDATO : "postula en"
    PARTIDO ||--o{ CANDIDATO : "representa"
    PARTIDO ||--o{ APODERADO : "designa"
    LOCAL_VOTACION ||--o{ MESA : "contiene"
    MESA ||--o{ VOCAL : "atendida por"
    MESA ||--o{ ESCRUTINIO : "registra"
    CANDIDATO ||--o{ ESCRUTINIO : "recibe votos"
    APODERADO ||--o{ APODERADO_MESA : "asignado"
    MESA ||--o{ APODERADO_MESA : "vigilada por"
    APODERADO_MESA ||--o{ TRANSMISION : "reporta"

    COMUNA { int comuna_id PK
             string nombre
             string region }
    PARTIDO { int partido_id PK
              string nombre
              string sigla }
    CANDIDATO { int candidato_id PK
                string dni
                string nombre_completo
                int partido_id FK
                int comuna_id FK }
    LOCAL_VOTACION { int local_id PK
                     string nombre
                     string direccion
                     int comuna_id FK }
    MESA { int mesa_id PK
           int numero
           int local_id FK
           string ubicacion
           string tipo "HOMBRES o MUJERES"
           int votantes_registrados
           int votos_emitidos
           int votos_nulos
           int votos_blancos
           boolean escrutada }
    VOCAL { int vocal_id PK
            string rut
            string nombre_completo
            int mesa_id FK
            string cargo "PRESIDENTE, SECRETARIO, VOCAL" }
    APODERADO { int apoderado_id PK
                string rut
                string nombre_completo
                string telefono
                int partido_id FK }
    APODERADO_MESA { int apoderado_id PK
                     int mesa_id PK }
    ESCRUTINIO { int mesa_id PK
                 int candidato_id PK
                 int votos }
    TRANSMISION { int transmision_id PK
                  int apoderado_id FK
                  int mesa_id FK
                  datetime fecha_hora
                  string operador_central }
```

## Modelo relacional

![Modelo relacional](modelo_relacional.png)

## Reglas del caso que están en la base

- Un apoderado puede estar como máximo en **dos mesas** y ambas deben ser del **mismo local**: trigger `trg_apoderado_max_dos_mesas` en `apoderado_mesa`.
- Una transmisión telefónica solo se puede registrar para una mesa que el apoderado tenga asignada (FK compuesta hacia `apoderado_mesa`).
- Los votos válidos de una mesa son la suma de `escrutinio.votos`; `votos_emitidos = válidos + nulos + blancos` en las mesas escrutadas.

Los scripts que crean este modelo están en `db/ddl/01_esquema_elecciones.sql` y `db/dml/02_datos_prueba_elecciones.sql`.
