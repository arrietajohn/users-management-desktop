-- =============================================================================
-- 03_opcional_corregir_edicion_duplicada.sql  (OPCIONAL)
-- En los datos de prueba originales, id_edicion 1 y 3 son la misma edición
-- (OB-001 / Sony Music / 1995-10-06). Se nota en la consulta C2 con el año 1995.
-- Ejecútelo solo si quiere eliminar el duplicado; en ese caso borre también la
-- fila (3, 'OB-001', 'Sony Music', '1995-10-06') de 02_dml_album_musical.sql
-- para que el script y la base remota sigan coincidiendo.
-- =============================================================================
DELETE FROM edicion WHERE id_edicion = 3;
