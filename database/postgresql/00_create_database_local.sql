-- ==========================================================================
-- Solo para PostgreSQL LOCAL (en Supabase no se usa: ya trae la base "postgres").
-- Crea el usuario de la aplicacion y la base del proyecto.
-- Ejecutar con el superusuario "postgres" y pasar la contrasena como variable,
-- para que nunca quede escrita en el repositorio:
--   psql -h localhost -U postgres -d postgres -v app_password='LA_CONTRASENA' -f database/postgresql/00_create_database_local.sql
-- ==========================================================================

CREATE ROLE "7502523001_Jarnedo" WITH LOGIN SUPERUSER CREATEDB CREATEROLE PASSWORD :'app_password';

CREATE DATABASE "7502523001_3_MODELOS"
    OWNER "7502523001_Jarnedo"
    ENCODING 'UTF8'
    TEMPLATE template0;
