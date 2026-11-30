-- ============================================================
-- Inserciones iniciales - Album musical (MySQL / Aiven)
-- Base de datos: defaultdb
-- Origen de los registros: Script_sql_taller_2.sql
--
-- IMPORTANTE:
-- 1. Ejecutar solamente cuando las 16 tablas estén vacías.
-- 2. Este archivo contiene únicamente INSERT; no crea ni elimina tablas.
-- 3. No requiere importar archivos CSV.
-- 4. Ejecutar una sola vez para evitar claves duplicadas.
-- ============================================================

USE defaultdb;

-- 1. Compañías discográficas
INSERT INTO companias_discograficas
    (nombre, calle, numero, pais, codigo_postal)
VALUES
    ('Sony Music', 'Avenida de la Música', '120', 'Estados Unidos', '10001'),
    ('Universal Music Group', 'Music Square', '222', 'Estados Unidos', '37203'),
    ('Warner Records', 'Burbank Boulevard', '330', 'Estados Unidos', '91505');

-- 2. Géneros musicales
INSERT INTO generos (id_genero, nombre)
VALUES
    (1, 'Pop'),
    (2, 'Rock'),
    (3, 'Salsa'),
    (4, 'Reguetón'),
    (5, 'Balada');

-- 3. Artistas
INSERT INTO artistas
    (id_artista, nombre, pais, estilo_musical, tipo)
VALUES
    (1, 'Shakira', 'Colombia', 'Pop', 'Individual'),
    (2, 'Juanes', 'Colombia', 'Rock', 'Individual'),
    (3, 'Soda Stereo', 'Argentina', 'Rock', 'Grupo'),
    (4, 'Grupo Niche', 'Colombia', 'Salsa', 'Grupo');

-- 4. Obras
INSERT INTO obra
    (clave_obra, nombre, nombre_compania_de_derechos)
VALUES
    ('OBR001', 'Pies Descalzos', 'Sony Music'),
    ('OBR002', 'Fijación Oral', 'Sony Music'),
    ('OBR003', 'Signos', 'Warner Records'),
    ('OBR004', 'Cielo de Tambores', 'Universal Music Group');

-- 5. Artistas individuales
INSERT INTO individuos (id_artista, nombre_artistico)
VALUES
    (1, 'Shakira'),
    (2, 'Juanes');

-- 6. Grupos
INSERT INTO grupos (id_artista, numero_integrantes)
VALUES
    (3, 3),
    (4, 3);

-- 7. Integrantes de los grupos
INSERT INTO integrantes (id_integrante, nombre, id_artista)
VALUES
    (1, 'Integrante 1 de Soda Stereo', 3),
    (2, 'Integrante 2 de Soda Stereo', 3),
    (3, 'Integrante 3 de Soda Stereo', 3),
    (4, 'Integrante 1 de Grupo Niche', 4),
    (5, 'Integrante 2 de Grupo Niche', 4),
    (6, 'Integrante 3 de Grupo Niche', 4);

-- 8. Relación entre obras y géneros
INSERT INTO obra_genero (clave_obra, id_genero)
VALUES
    ('OBR001', 1),
    ('OBR002', 1),
    ('OBR003', 2),
    ('OBR004', 3);

-- 9. Relación entre artistas y obras
INSERT INTO participa_en (id_artista, clave_obra)
VALUES
    (1, 'OBR001'),
    (1, 'OBR002'),
    (3, 'OBR003'),
    (4, 'OBR004');

-- 10. CD
INSERT INTO cds (numero_cd, pvp, existencias, stock_minimo, clave_obra)
VALUES
    (101, 35000, 20, 5, 'OBR001'),
    (102, 38000, 15, 5, 'OBR002'),
    (103, 32000, 12, 4, 'OBR003'),
    (104, 30000, 18, 5, 'OBR004');

-- 11. Colecciones
INSERT INTO colecciones
    (clave_obra, numero_coleccion, promotor, pvp, existencias, stock_minimo)
VALUES
    ('OBR001', 201, 'Sony Music', 65000, 10, 3),
    ('OBR003', 202, 'Warner Records', 60000, 8, 2);

-- 12. CD que componen cada colección
INSERT INTO compuesta_por (clave_coleccion, clave_cd)
VALUES
    (201, 101),
    (202, 103);

-- 13. Ediciones
INSERT INTO ediciones
    (id_edicion, fecha_edicion, numero_cd, clave_obra, nombre_compania)
VALUES
    (1, '1995-10-06', 101, 'OBR001', 'Sony Music'),
    (2, '2005-06-03', 102, 'OBR002', 'Sony Music'),
    (3, '1986-11-10', 103, 'OBR003', 'Warner Records'),
    (4, '1994-06-14', 104, 'OBR004', 'Universal Music Group');

-- 14. Pistas (registros incluidos directamente en SQL; no se usa CSV)
INSERT INTO pistas (clave_obra_cd, numero_pista, titulo, duracion)
VALUES
    ('OBR001', 1, 'Estoy aquí', '00:03:55'),
    ('OBR001', 2, 'Antología', '00:04:12'),
    ('OBR002', 3, 'La tortura', '00:03:35'),
    ('OBR002', 4, 'Día de enero', '00:02:55'),
    ('OBR003', 5, 'Signos', '00:05:15'),
    ('OBR003', 6, 'Persiana americana', '00:04:53'),
    ('OBR004', 7, 'Una aventura', '00:05:20'),
    ('OBR004', 8, 'Busca por dentro', '00:05:10');

-- 15. Ventas
INSERT INTO ventas (id_venta, fecha, total)
VALUES
    (1, '2026-10-20', 65000),
    (2, '2026-10-21', 60000),
    (3, '2026-10-22', 130000);

-- 16. Detalle de ventas
INSERT INTO detalle_ventas (id_venta, clave_coleccion, cantidad)
VALUES
    (1, 201, 1),
    (2, 202, 1),
    (3, 201, 2);

-- Comprobación: cantidad de registros insertados por tabla
SELECT 'artistas' AS tabla, COUNT(*) AS registros FROM artistas
UNION ALL SELECT 'obra', COUNT(*) FROM obra
UNION ALL SELECT 'companias_discograficas', COUNT(*) FROM companias_discograficas
UNION ALL SELECT 'generos', COUNT(*) FROM generos
UNION ALL SELECT 'ventas', COUNT(*) FROM ventas
UNION ALL SELECT 'cds', COUNT(*) FROM cds
UNION ALL SELECT 'colecciones', COUNT(*) FROM colecciones
UNION ALL SELECT 'compuesta_por', COUNT(*) FROM compuesta_por
UNION ALL SELECT 'detalle_ventas', COUNT(*) FROM detalle_ventas
UNION ALL SELECT 'ediciones', COUNT(*) FROM ediciones
UNION ALL SELECT 'grupos', COUNT(*) FROM grupos
UNION ALL SELECT 'individuos', COUNT(*) FROM individuos
UNION ALL SELECT 'integrantes', COUNT(*) FROM integrantes
UNION ALL SELECT 'obra_genero', COUNT(*) FROM obra_genero
UNION ALL SELECT 'participa_en', COUNT(*) FROM participa_en
UNION ALL SELECT 'pistas', COUNT(*) FROM pistas;
