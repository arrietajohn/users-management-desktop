-- ==========================================================================
-- Solo para SUPABASE. Ejecutar despues de 01_schema.sql y 02_data.sql.
-- Supabase publica las tablas del esquema public en su API web (Data API).
-- Activar Row Level Security sin politicas bloquea ese acceso publico.
-- La aplicacion no se ve afectada: se conecta por JDBC como "postgres",
-- dueno de las tablas, y los duenos no estan sujetos a RLS.
-- ==========================================================================

ALTER TABLE cliente            ENABLE ROW LEVEL SECURITY;
ALTER TABLE agente_casting     ENABLE ROW LEVEL SECURITY;
ALTER TABLE representante      ENABLE ROW LEVEL SECURITY;
ALTER TABLE casting            ENABLE ROW LEVEL SECURITY;
ALTER TABLE casting_presencial ENABLE ROW LEVEL SECURITY;
ALTER TABLE casting_online     ENABLE ROW LEVEL SECURITY;
ALTER TABLE perfil_requerido   ENABLE ROW LEVEL SECURITY;
ALTER TABLE fase               ENABLE ROW LEVEL SECURITY;
ALTER TABLE prueba             ENABLE ROW LEVEL SECURITY;
ALTER TABLE candidato          ENABLE ROW LEVEL SECURITY;
ALTER TABLE candidato_nino     ENABLE ROW LEVEL SECURITY;
ALTER TABLE perfil_candidato   ENABLE ROW LEVEL SECURITY;
ALTER TABLE resultado_prueba   ENABLE ROW LEVEL SECURITY;
ALTER TABLE users              ENABLE ROW LEVEL SECURITY;
