-- ==========================================================================
-- DML - Agencia de Castings (datos de prueba ficticios)
-- Motor: PostgreSQL (local o Supabase)
-- Ejecutar despues de 01_schema.sql, conectado a la base del proyecto:
--   psql -h localhost -U 7502523001_Jarnedo -d 7502523001_3_MODELOS -f database/postgresql/02_data.sql
-- Los datos son los mismos del respaldo de SQL Server (database/01_agencia_castings_backup.sql).
-- ==========================================================================

BEGIN;

-- El trigger se desactiva durante la carga para que los resultados de prueba
-- se inserten tal como estan en los datos de prueba.
ALTER TABLE prueba DISABLE TRIGGER trg_resultados_auto;

-- representante
INSERT INTO representante (id_representante, nombre, telefono, direccion) VALUES (1, 'Elite Casting Group', '3104445566', 'Cl 72 #5-83, Bogota');
INSERT INTO representante (id_representante, nombre, telefono, direccion) VALUES (2, 'Caribe Talent Agency', '3156667788', 'Cra 54 #68-12, Barranquilla');

-- agente_casting
INSERT INTO agente_casting (num_empleado, dni, nombre, direccion) VALUES ('AGE101', '1143000101', 'Monica Salgado', 'Getsemani, Cartagena');
INSERT INTO agente_casting (num_empleado, dni, nombre, direccion) VALUES ('AGE102', '1143000102', 'Javier Polo', 'El Rodadero, Santa Marta');
INSERT INTO agente_casting (num_empleado, dni, nombre, direccion) VALUES ('AGE103', '80123456', 'Natalia Bermudez', 'Chico, Bogota');

-- cliente
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI101', 'Vogue Andino S.A.S', 'Cl 45 #12-30, Bogota', '6014561234', 'Paola Restrepo', 'MODA');
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI102', 'Faro Films Ltda', 'Cra 9 #20-15, Santa Marta', '6054321122', 'Hector Navarro', 'PUBLICIDAD_CINE');
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI103', 'Textiles del Sinu', 'Av. Primera #8-40, Monteria', '6047893344', 'Lina Cardenas', 'MODA');
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI104', 'Agencia Brillo Creativo', 'Cl 93 #11-28, Bogota', '6013337788', 'Ruben Ospina', 'PUBLICIDAD_CINE');
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI105', 'Atelier Coralina', 'Cra 2 #5-60, San Andres', '6085126677', 'Diana Archbold', 'MODA');
INSERT INTO cliente (codigo, nombre, direccion, telefono, persona_contacto, tipo_actividad) VALUES ('CLI106', 'Mangle Producciones', 'Cl 30 #17-09, Barranquilla', '6053698855', 'Esteban Vargas', 'PUBLICIDAD_CINE');

-- candidato
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN101', 1, 'Mariana Zuluaga', 'Laureles, Medellin', '3117770101', '1999-02-11', 'fotos/can101.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN102', NULL, 'Sebastian Rincon', 'Cedritos, Bogota', '3117770102', '1996-07-23', 'fotos/can102.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN103', 2, 'Daniela Mercado', 'Alto Prado, Barranquilla', '3117770103', '1992-10-05', 'fotos/can103.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN104', NULL, 'Juan Pablo Castro', 'Bocagrande, Cartagena', '3117770104', '1994-12-19', 'fotos/can104.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN105', 1, 'Valentina Rojas', 'Chapinero, Bogota', '3117770105', '2002-04-30', 'fotos/can105.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN106', 2, 'Andres Felipe Mora', 'El Prado, Santa Marta', '3117770106', '1989-08-14', 'fotos/can106.jpg', 'ADULTO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN107', NULL, 'Sofia Herrera', 'Manga, Cartagena', '3117770107', '2015-06-02', 'fotos/can107.jpg', 'NINO');
INSERT INTO candidato (codigo_candidato, id_representante, nombre, direccion, telefono, fecha_nacimiento, fotografia, tipo) VALUES ('CAN108', 2, 'Martin Ochoa', 'Riomar, Barranquilla', '3117770108', '2013-09-21', 'fotos/can108.jpg', 'NINO');

-- candidato_nino
INSERT INTO candidato_nino (codigo_candidato, nombre_tutor) VALUES ('CAN107', 'Claudia Herrera');
INSERT INTO candidato_nino (codigo_candidato, nombre_tutor) VALUES ('CAN108', 'Ricardo Ochoa');

-- perfil_candidato
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (1, 'CAN101', 'Antioquia', 'F', '1.72-1.80', '18-25', 'Castano', 'Verde', 'MODELO', 'Pasarela internacional');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (2, 'CAN102', 'Cundinamarca', 'M', '1.80-1.88', '25-30', 'Negro', 'Cafe', 'MODELO', 'Catalogos de ropa deportiva');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (3, 'CAN103', 'Atlantico', 'F', '1.60-1.68', '30-35', 'Negro', 'Cafe', 'ACTOR', 'Telenovelas nacionales');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (4, 'CAN104', 'Bolivar', 'M', '1.78-1.85', '25-35', 'Castano', 'Miel', 'AMBOS', 'Comerciales y pasarela');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (5, 'CAN105', 'Cundinamarca', 'F', '1.68-1.75', '18-25', 'Rubio', 'Azul', 'MODELO', 'Fotografia editorial');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (6, 'CAN106', 'Magdalena', 'M', '1.75-1.82', '35-40', 'Canoso', 'Cafe', 'ACTOR', 'Teatro y cine independiente');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (7, 'CAN107', 'Bolivar', 'F', '1.10-1.25', '6-12', 'Castano', 'Cafe', 'ACTOR', 'Comerciales infantiles');
INSERT INTO perfil_candidato (id_perfil, codigo_candidato, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (8, 'CAN108', 'Atlantico', 'M', '1.30-1.45', '6-12', 'Negro', 'Negro', 'ACTOR', 'Sin experiencia');

-- casting
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS101', 'CLI106', 'Coleccion Primavera Andina', 'Modelos para lookbook de primavera', '2025-02-10', 3200000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS102', 'CLI106', 'Pelicula Sierra Nevada', 'Actores secundarios para largometraje', '2025-03-22', 12500000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS103', 'CLI106', 'Desfile Moda Sinu', 'Modelos para desfile regional', '2025-05-18', 4100000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS104', 'CLI106', 'Catalogo Coralina Online', 'Seleccion por video para catalogo', '2025-06-03', 1500000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS105', 'CLI106', 'Comercial Bebida Energetica', 'Casting virtual para comercial', '2025-07-15', 2800000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('CAS106', 'CLI106', 'Serie Web Manglar', 'Actores para serie web', '2025-09-01', 2200000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB01', 'CLI106', 'Campana Navidad', 'Modelos para catalogo navideno', '2025-11-01', 2100000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB02', 'CLI106', '20251225', 'Actores para comercial bancario', '2025-10-10', 2750000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB03', 'CLI106', 'Desfile Primavera', 'Modelos para pasarela', '2025-03-18', 2600000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB04', 'CLI106', 'Pelicula Corta Barrio', 'Actores naturales', '2025-05-05', 3900000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB05', 'CLI106', 'Catalogo Deportivo', 'Modelos fitness', '2025-02-27', 1700000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB06', 'CLI106', 'ABC Pasarela Joven', 'Desfile juvenil', '2025-02-14', 1800000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB07', 'CLI101', 'ABC Moda Infantil', NULL, '2025-03-03', 2200000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB08', 'CLI106', 'Spot Lanzamiento XYZ', 'Comercial de lanzamiento', '2025-04-09', 5200000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB09', 'CLI101', 'Comercial Bebida XYZ', NULL, '2025-05-21', 2000000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB10', 'CLI106', 'Campana ABCD Verano', 'Campana de verano', '2025-06-30', 3500000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB11', 'CLI101', 'Catalogo Otono', NULL, '2025-07-12', 1200000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB12', 'CLI106', 'Serie Policial', 'Actores para serie', '2025-08-18', 7600000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB13', 'CLI106', 'Revista Moda Cafe', 'Sesion editorial', '2025-09-05', 2000000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB14', 'CLI101', 'Videoclip Urbano', NULL, '2025-09-25', 2900000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB15', 'CLI106', 'Lookbook ABCD Denim', 'Catalogo denim', '2025-10-02', 1600000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB16', 'CLI106', 'Documental Rio', 'Narradores y actores', '2025-10-15', 4100000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB17', 'CLI101', 'Desfile Gala', NULL, '2025-11-03', 6300000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB18', 'CLI106', 'Teaser Pelicula XYZ', 'Teaser promocional', '2025-11-20', 3100000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB19', 'CLI106', 'Campana Escolar', 'Uniformes escolares', '2025-12-01', 1400000.00, 'PRESENCIAL');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB25', 'CLI106', 'Fecha b', 'Formato 01/14/2023', '2023-01-14', 1500000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB28', 'CLI106', 'Fecha e', 'Formato 12-30-2023', '2023-12-30', 1500000.00, 'ONLINE');
INSERT INTO casting (codigo_casting, codigo_cliente, nombre, descripcion, fecha_contratacion, costo, modalidad) VALUES ('LAB30', 'CLI106', 'Fecha g', 'Formato 2023-06-21', '2023-06-21', 1500000.00, 'ONLINE');

-- casting_presencial
INSERT INTO casting_presencial (codigo_casting, num_empleado, num_personas_requeridas, ubicacion) VALUES ('CAS101', 'AGE103', 12, 'Cl 45 #12-30, Bogota');
INSERT INTO casting_presencial (codigo_casting, num_empleado, num_personas_requeridas, ubicacion) VALUES ('CAS102', 'AGE102', 25, 'Cra 9 #20-15, Santa Marta');
INSERT INTO casting_presencial (codigo_casting, num_empleado, num_personas_requeridas, ubicacion) VALUES ('CAS103', 'AGE101', 8, 'Av. Primera #8-40, Monteria');

-- casting_online
INSERT INTO casting_online (codigo_casting, plataforma) VALUES ('CAS104', 'Google Meet');
INSERT INTO casting_online (codigo_casting, plataforma) VALUES ('CAS105', 'Zoom');
INSERT INTO casting_online (codigo_casting, plataforma) VALUES ('CAS106', 'Microsoft Teams');

-- perfil_requerido
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (1, 'CAS101', 'Cundinamarca', 'F', '1.70-1.82', '18-28', 'Indiferente', 'Indiferente', 'MODELO', 'Pasarela');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (2, 'CAS101', NULL, 'M', '1.78-1.90', '20-32', 'Indiferente', 'Indiferente', 'MODELO', 'Catalogo');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (3, 'CAS102', NULL, 'F', '1.55-1.75', '25-40', NULL, NULL, 'ACTOR', 'Cine o TV');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (4, 'CAS102', NULL, 'M', '1.70-1.90', '30-45', NULL, NULL, 'ACTOR', 'Teatro');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (5, 'CAS102', NULL, 'F', '1.05-1.30', '6-10', NULL, NULL, 'ACTOR', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (6, 'CAS103', 'Cordoba', 'F', '1.68-1.80', '18-30', NULL, NULL, 'MODELO', 'Pasarela');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (7, 'CAS104', NULL, 'F', NULL, '18-30', NULL, NULL, 'MODELO', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (8, 'CAS105', NULL, NULL, NULL, '20-35', NULL, NULL, 'ACTOR', 'Comerciales');
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (10, 'LAB01', NULL, 'F', NULL, '18-30', NULL, NULL, 'MODELO', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (11, 'LAB02', NULL, 'M', NULL, '25-45', NULL, NULL, 'ACTOR', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (12, 'LAB03', NULL, 'F', NULL, '18-28', NULL, NULL, 'MODELO', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (13, 'LAB04', NULL, 'M', NULL, '20-40', NULL, NULL, 'ACTOR', NULL);
INSERT INTO perfil_requerido (id_perfil_req, codigo_casting, provincia, sexo, rango_altura, rango_edad, color_pelo, color_ojos, especialidad, experiencia_previa) VALUES (14, 'LAB05', NULL, 'F', NULL, '18-35', NULL, NULL, 'AMBOS', NULL);

-- fase
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (1, 'CAS101', 1, '2025-02-15');
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (2, 'CAS101', 2, '2025-02-22');
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (3, 'CAS102', 1, '2025-03-28');
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (4, 'CAS102', 2, '2025-04-04');
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (5, 'CAS102', 3, '2025-04-11');
INSERT INTO fase (id_fase, codigo_casting, numero_identificacion, fecha_inicio) VALUES (6, 'CAS103', 1, '2025-05-25');

-- prueba
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (1, 1, 1, '2025-02-15', 'Estudio 1', 'Pasarela con vestuario');
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (2, 1, 2, '2025-02-16', 'Estudio 1', 'Sesion de fotos');
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (3, 2, 1, '2025-02-22', 'Estudio 2', 'Entrevista con disenador');
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (4, 3, 1, '2025-03-28', 'Set A', 'Lectura de libreto');
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (5, 4, 1, '2025-04-04', 'Set B', 'Escena dramatica');
INSERT INTO prueba (id_prueba, id_fase, numero_prueba, fecha, sala, descripcion) VALUES (6, 6, 1, '2025-05-25', 'Salon Monteria', 'Ensayo de desfile');

-- resultado_prueba
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (1, 1, 'CAN101', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (2, 1, 'CAN102', 'RECHAZADO', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (3, 1, 'CAN104', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (4, 1, 'CAN105', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (5, 2, 'CAN101', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (6, 2, 'CAN102', 'RECHAZADO', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (7, 2, 'CAN104', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (8, 2, 'CAN105', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (9, 3, 'CAN101', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (10, 3, 'CAN102', 'RECHAZADO', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (11, 3, 'CAN104', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (12, 3, 'CAN105', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (13, 4, 'CAN103', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (14, 4, 'CAN104', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (15, 4, 'CAN106', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (16, 4, 'CAN107', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (17, 4, 'CAN108', 'RECHAZADO', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (18, 5, 'CAN103', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (19, 5, 'CAN104', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (20, 5, 'CAN106', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (21, 5, 'CAN107', 'PENDIENTE', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (22, 5, 'CAN108', 'RECHAZADO', 'Evaluado por el agente', FALSE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (23, 6, 'CAN101', 'APROBADO', 'Evaluado por el agente', TRUE);
INSERT INTO resultado_prueba (id_resultado, id_prueba, codigo_candidato, resultado, observaciones, seleccionado) VALUES (24, 6, 'CAN105', 'PENDIENTE', 'Evaluado por el agente', FALSE);

ALTER TABLE prueba ENABLE TRIGGER trg_resultados_auto;

-- Ajusta las secuencias de las columnas IDENTITY despues de insertar IDs explicitos.
SELECT setval(pg_get_serial_sequence('representante', 'id_representante'), (SELECT MAX(id_representante) FROM representante));
SELECT setval(pg_get_serial_sequence('perfil_candidato', 'id_perfil'), (SELECT MAX(id_perfil) FROM perfil_candidato));
SELECT setval(pg_get_serial_sequence('perfil_requerido', 'id_perfil_req'), (SELECT MAX(id_perfil_req) FROM perfil_requerido));
SELECT setval(pg_get_serial_sequence('fase', 'id_fase'), (SELECT MAX(id_fase) FROM fase));
SELECT setval(pg_get_serial_sequence('prueba', 'id_prueba'), (SELECT MAX(id_prueba) FROM prueba));
SELECT setval(pg_get_serial_sequence('resultado_prueba', 'id_resultado'), (SELECT MAX(id_resultado) FROM resultado_prueba));

-- Usuario administrador inicial para probar el login (opcion 6).
-- Email: admin@castings.local  |  Contrasena: Admin1234!  (hash BCrypt, costo 12)
INSERT INTO users (id, name, email, password, role, status, created_at, updated_at)
VALUES ('7f3c2a10-5b1e-4c9d-9a2f-1e8b6d4c3a01', 'Administrador', 'admin@castings.local',
        '$2a$12$BapXu.atFxcAFyiTeHn3nOs4/UsNiIJElAmesAWms4kS.nqJEYZY2', 'ADMIN', 'ACTIVE', NOW(), NOW());

COMMIT;
