-- =============================================================================
-- 02_dml_album_musical.sql  -  CEA "Álbum musical" (Ejercicio 13)
-- DML: datos de prueba (solo datos ficticios/de catálogo; sin credenciales).
-- Ejecutar DESPUÉS de 01_ddl_album_musical.sql.
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---- discografica (7 filas) ----
INSERT INTO `discografica` VALUES
  ('Ariola España','España','Paseo de la Castellana','28046','95'),
  ('Codiscos','Colombia','Carrera 67','050024','14-45'),
  ('Discos Fuentes','Colombia','Carrera 51','050015','13-223'),
  ('EMI Records','Reino Unido','Kensington High St','W8 5SW','27'),
  ('Sony Music','Estados Unidos','Madison Avenue','10022','25'),
  ('Universal Music','Estados Unidos','Colorado Avenue','90404','2220'),
  ('Warner Music','Estados Unidos','Broadway','10019','1633');

-- ---- artista (10 filas) ----
INSERT INTO `artista` VALUES
  ('Daft Punk','Francia','Electrónica','Dúo',2,'Thomas Bangalter, Guy-Manuel de Homem-Christo'),
  ('Grupo Niche','Colombia','Salsa','Orquesta',12,'Jairo Varela, Charlie Cardona, Willy García, Javier Vásquez'),
  ('Joaquín Sabina','España','Cantautor','Solista',1,'Joaquín Ramón Martínez Sabina'),
  ('Juanes','Colombia','Rock Latino','Solista',1,'Juan Esteban Aristizábal Vásquez'),
  ('Mecano','España','Pop','Banda',3,'Ana Torroja, Nacho Cano, José María Cano'),
  ('Nirvana','Estados Unidos','Grunge','Banda',3,'Kurt Cobain, Krist Novoselic, Dave Grohl'),
  ('Queen','Reino Unido','Rock','Banda',4,'Freddie Mercury, Brian May, Roger Taylor, John Deacon'),
  ('Shakira','Colombia','Pop Latino','Solista',1,'Shakira Isabel Mebarak Ripoll'),
  ('Soda Stereo','Argentina','Rock en Español','Banda',3,'Gustavo Cerati, Zeta Bosio, Charly Alberti'),
  ('The Smashing Pumpkins','Estados Unidos','Rock Alternativo','Banda',4,'Billy Corgan, James Iha, Darcy Wretzky, Jimmy Chamberlin');

-- ---- obra (19 filas) ----
INSERT INTO `obra` VALUES
  ('CD-001','In Utero','Grunge','Universal Music'),
  ('CD-002','Siamese Dream','Rock Alternativo','EMI Records'),
  ('CD-003','MTV Unplugged in New York','Grunge','Universal Music'),
  ('COL-001','Colección Rock Alternativo 90s','Grunge','Warner Music'),
  ('COL-002','Antología Grunge 90s','Grunge','Universal Music'),
  ('OB-001','Pies Descalzos','Pop Latino','Sony Music'),
  ('OB-002','Fijación Oral Vol. 1','Pop Latino','Sony Music'),
  ('OB-003','Un Día Normal','Rock Latino','Universal Music'),
  ('OB-004','Signos','Rock en Español','Sony Music'),
  ('OB-005','Nevermind','Grunge','EMI Records'),
  ('OB-006','Random Access Memories','Electrónica','Sony Music'),
  ('OB-007','Cielo de Tambores','Salsa','Codiscos'),
  ('OB-008','Clásicos de la Provincia','Vallenato','Discos Fuentes'),
  ('OB-009','A Night at the Opera','Rock','EMI Records'),
  ('OB-010','Mellon Collie and the Infinite Sadness','Rock Alternativo','Warner Music'),
  ('OB-011','Canción Animal','Rock en Español','Sony Music'),
  ('OB-012','19 Días y 500 Noches','Cantautor','Ariola España'),
  ('OB-013','Descanso Dominical','Pop','Ariola España'),
  ('OB-014','The Wall (Edición Extendida)','Rock','EMI Records');

-- ---- cd_individual (17 filas) ----
INSERT INTO `cd_individual` VALUES
  ('CD-001',62000.00,18,5),
  ('CD-002',65000.00,15,4),
  ('CD-003',58000.00,22,6),
  ('OB-001',45000.00,25,5),
  ('OB-002',52000.00,18,5),
  ('OB-003',48000.00,30,8),
  ('OB-004',55000.00,12,4),
  ('OB-005',60000.00,20,5),
  ('OB-006',75000.00,15,3),
  ('OB-007',42000.00,40,10),
  ('OB-008',40000.00,35,10),
  ('OB-009',80000.00,10,3),
  ('OB-010',50000.00,22,6),
  ('OB-011',56000.00,16,4),
  ('OB-012',49000.00,15,4),
  ('OB-013',46000.00,20,5),
  ('OB-014',85000.00,12,3);

-- ---- coleccion (13 filas) ----
INSERT INTO `coleccion` VALUES
  ('Antología Sabina','OB-012',115000.00,10,2),
  ('Clásicos del Rock Mundial','OB-009',135000.00,14,3),
  ('Éxitos Latinos 90s','OB-001',95000.00,14,3),
  ('Éxitos Latinos 90s','OB-008',95000.00,14,3),
  ('Geffen / DGC','COL-002',150000.00,10,2),
  ('Leyendas del Rock','OB-004',120000.00,10,2),
  ('Leyendas del Rock','OB-009',120000.00,10,2),
  ('Pop Mundial Hits','OB-002',110000.00,16,4),
  ('Pop Mundial Hits','OB-010',110000.00,16,4),
  ('Rock de Estadio','OB-014',145000.00,9,2),
  ('Salsa y Sabor Colombiano','OB-007',85000.00,20,5),
  ('Sonidos Electrónicos','OB-006',130000.00,8,2),
  ('Sub Pop / Geffen','COL-001',140000.00,12,3);

-- ---- edicion (17 filas) ----
INSERT INTO `edicion` VALUES
  (1,'OB-001','Sony Music','1995-10-06'),
  (2,'COL-001','Warner Music','2020-06-15'),
  (3,'OB-001','Sony Music','1995-10-06'),
  (4,'OB-002','Sony Music','2005-06-03'),
  (5,'OB-003','Universal Music','2002-05-21'),
  (6,'OB-004','Sony Music','1986-11-10'),
  (7,'OB-005','EMI Records','1991-09-24'),
  (8,'OB-006','Sony Music','2013-05-17'),
  (9,'OB-007','Codiscos','1990-11-20'),
  (10,'OB-008','Discos Fuentes','1993-08-24'),
  (11,'OB-009','EMI Records','1975-11-21'),
  (12,'OB-010','Warner Music','1995-10-24'),
  (13,'OB-001','Universal Music','2020-11-20'),
  (14,'OB-012','Ariola España','1999-09-06'),
  (15,'OB-013','Ariola España','1988-05-24'),
  (16,'OB-014','EMI Records','1979-11-30'),
  (17,'OB-014','Sony Music','2020-03-10');

-- ---- pista (30 filas) ----
INSERT INTO `pista` VALUES
  ('CD-001',1,'Heart-Shaped Box',281),
  ('CD-001',2,'Rape Me',170),
  ('CD-002',1,'Cherub Rock',298),
  ('CD-002',2,'Today',201),
  ('CD-003',1,'About a Girl',217),
  ('OB-001',1,'Estoy Aquí',232),
  ('OB-001',2,'Antología',254),
  ('OB-001',3,'Pies Descalzos, Sueños Blancos',205),
  ('OB-002',1,'La Tortura',213),
  ('OB-002',2,'No',287),
  ('OB-003',1,'A Dios le Pido',205),
  ('OB-003',2,'Es Por Ti',251),
  ('OB-004',1,'Persiana Americana',293),
  ('OB-004',2,'Prófugos',318),
  ('OB-005',1,'Smells Like Teen Spirit',301),
  ('OB-005',2,'Come As You Are',219),
  ('OB-006',1,'Get Lucky',369),
  ('OB-006',2,'Instant Crush',337),
  ('OB-007',1,'Cali Pachanguero',298),
  ('OB-007',2,'Una Aventura',315),
  ('OB-008',1,'La Gota Fría',215),
  ('OB-009',1,'Bohemian Rhapsody',354),
  ('OB-010',1,'1979',266),
  ('OB-011',1,'De Música Ligera',212),
  ('OB-012',1,'19 Días y 500 Noches',240),
  ('OB-013',1,'Mujer Contra Mujer',245),
  ('OB-014',1,'In the Flesh?',700),
  ('OB-014',2,'Another Brick in the Wall',720),
  ('OB-014',3,'Comfortably Numb',750),
  ('OB-014',4,'Run Like Hell',680);

-- ---- reg_venta (17 filas) ----
INSERT INTO `reg_venta` VALUES
  (1001,'OB-001','2025-01-15 10:30:00',3,45000.00),
  (1002,'OB-002','2025-01-18 14:20:00',2,52000.00),
  (1003,'OB-003','2025-02-02 16:45:00',5,48000.00),
  (1004,'OB-004','2025-02-10 11:10:00',1,55000.00),
  (1005,'OB-005','2025-02-22 18:00:00',4,60000.00),
  (1006,'OB-006','2025-03-05 09:50:00',2,75000.00),
  (1007,'OB-007','2025-03-12 15:15:00',6,42000.00),
  (1008,'OB-008','2025-03-20 12:40:00',4,40000.00),
  (1009,'OB-009','2025-04-01 17:25:00',2,80000.00),
  (1010,'OB-010','2025-04-14 13:05:00',3,50000.00),
  (1011,'OB-001','2025-05-03 19:30:00',2,45000.00),
  (1012,'OB-007','2025-05-19 10:15:00',5,42000.00),
  (1013,'CD-001','2025-05-25 14:10:00',4,62000.00),
  (1014,'CD-002','2025-05-28 16:40:00',3,65000.00),
  (2001,'OB-005','2026-02-14 11:20:00',4,60000.00),
  (2002,'OB-012','2026-05-10 15:45:00',3,49000.00),
  (2003,'COL-001','2026-08-22 17:10:00',2,140000.00);

SET FOREIGN_KEY_CHECKS = 1;
