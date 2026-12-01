-- =====================================================================
-- Datos de prueba - School Events & Badges API
-- Compatible con PostgreSQL / YugabyteDB (YSQL). Idempotente: se puede
-- ejecutar varias veces sin duplicar datos ni producir errores.
--
-- Requisitos: las tablas ya deben existir (arranque la aplicacion una vez
-- con spring.jpa.hibernate.ddl-auto=update).
--
-- No se insertan IDs explicitos: las columnas id son IDENTITY y los
-- registros se relacionan por llaves naturales (correo, nombre). Asi los
-- contadores de identidad no se desincronizan con los INSERT de la API.
--
-- Ejecucion:  ysqlsh / psql -h <host> -p 5433 -U admin -d yugabyte -f seed_data.sql
-- (Spring NO ejecuta este archivo automaticamente.)
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- Usuarios (UNIQUE correo)
-- ---------------------------------------------------------------------
INSERT INTO usuario (nombre, apellido, correo, fecha_registro) VALUES
    ('Ana',   'Martinez',  'ana.martinez@alumno.ipn.mx',  DATE '2026-11-01'),
    ('Luis',  'Hernandez', 'luis.hernandez@alumno.ipn.mx', DATE '2026-11-02'),
    ('Sofia', 'Ramirez',   'sofia.ramirez@alumno.ipn.mx',  DATE '2026-11-03')
ON CONFLICT (correo) DO NOTHING;

-- ---------------------------------------------------------------------
-- Categorias (UNIQUE nombre)
-- ---------------------------------------------------------------------
INSERT INTO categoria (nombre, descripcion) VALUES
    ('Hackathon',      'Competencias intensivas de desarrollo de software en equipo'),
    ('Taller Técnico', 'Sesiones practicas para aprender una tecnologia o herramienta'),
    ('Conferencia',    'Platicas y ponencias de expertos de la industria y la academia'),
    ('Torneo',         'Competencias individuales o por equipos con ranking')
ON CONFLICT (nombre) DO NOTHING;

-- ---------------------------------------------------------------------
-- Insignias (UNIQUE nombre)
-- ---------------------------------------------------------------------
INSERT INTO insignia (nombre, descripcion, icono, puntos) VALUES
    ('Primer Paso',         'Asististe a tu primer taller tecnico',        'badge-primer-paso.png', 10),
    ('Hacker',              'Completaste un hackathon',                   'badge-hacker.png',      50),
    ('Competidor',          'Participaste en un torneo de programacion',  'badge-competidor.png',  30),
    ('Asistente Constante', 'Reconocimiento por participacion recurrente', 'badge-constante.png',   20)
ON CONFLICT (nombre) DO NOTHING;

-- ---------------------------------------------------------------------
-- Eventos publicados (sin llave unica: se evita duplicar por nombre)
-- ---------------------------------------------------------------------
INSERT INTO evento (nombre, descripcion, fecha_inicio, fecha_fin, estado, cupo, lugar, modalidad, dificultad)
SELECT v.nombre, v.descripcion, v.fecha_inicio, v.fecha_fin, v.estado, v.cupo, v.lugar, v.modalidad, v.dificultad
FROM (VALUES
    ('Hackathon IPN 2026',
     'Hackathon de 24 horas con conferencias magistrales y retos de la industria',
     TIMESTAMP '2026-11-20 09:00', TIMESTAMP '2026-11-21 09:00',
     'PUBLICADO', 50, 'Edificio de Gobierno, Zacatenco', 'PRESENCIAL', 'INTERMEDIO'),
    ('Taller de Spring Boot',
     'Construccion de APIs REST con Spring Boot, JPA y Swagger',
     TIMESTAMP '2027-01-15 16:00', TIMESTAMP '2027-01-15 19:00',
     'PUBLICADO', 30, 'Laboratorio 3, ESCOM', 'HIBRIDA', 'BASICO'),
    ('Torneo de Programación Competitiva',
     'Torneo estilo ICPC por equipos de tres integrantes',
     TIMESTAMP '2027-02-20 10:00', TIMESTAMP '2027-02-20 15:00',
     'PUBLICADO', 100, 'Plataforma en linea', 'VIRTUAL', 'AVANZADO')
) AS v(nombre, descripcion, fecha_inicio, fecha_fin, estado, cupo, lugar, modalidad, dificultad)
WHERE NOT EXISTS (SELECT 1 FROM evento e WHERE e.nombre = v.nombre);

-- ---------------------------------------------------------------------
-- evento_categoria (PK id_evento, id_categoria)
-- ---------------------------------------------------------------------
INSERT INTO evento_categoria (id_evento, id_categoria)
SELECT e.id, c.id
FROM (VALUES
    ('Hackathon IPN 2026',                 'Hackathon'),
    ('Hackathon IPN 2026',                 'Conferencia'),
    ('Taller de Spring Boot',              'Taller Técnico'),
    ('Torneo de Programación Competitiva', 'Torneo')
) AS v(evento, categoria)
JOIN evento e    ON e.nombre = v.evento
JOIN categoria c ON c.nombre = v.categoria
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- evento_insignia (PK id_evento, id_insignia)
-- ---------------------------------------------------------------------
INSERT INTO evento_insignia (id_evento, id_insignia)
SELECT e.id, i.id
FROM (VALUES
    ('Hackathon IPN 2026',                 'Hacker'),
    ('Taller de Spring Boot',              'Primer Paso'),
    ('Torneo de Programación Competitiva', 'Competidor'),
    ('Torneo de Programación Competitiva', 'Asistente Constante')
) AS v(evento, insignia)
JOIN evento e   ON e.nombre = v.evento
JOIN insignia i ON i.nombre = v.insignia
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Inscripciones (sin llave unica: una por usuario/evento)
--   Ana  -> Hackathon IPN 2026     (asistio)
--   Luis -> Taller de Spring Boot  (pendiente de asistir)
-- ---------------------------------------------------------------------
INSERT INTO inscripcion (id_usuario, id_evento, fecha_inscripcion, estado)
SELECT u.id, e.id, v.fecha, v.estado
FROM (VALUES
    ('ana.martinez@alumno.ipn.mx',   'Hackathon IPN 2026',    DATE '2026-11-10', 'CONFIRMADA'),
    ('luis.hernandez@alumno.ipn.mx', 'Taller de Spring Boot', DATE '2026-11-25', 'CONFIRMADA')
) AS v(correo, evento, fecha, estado)
JOIN usuario u ON u.correo = v.correo
JOIN evento e  ON e.nombre = v.evento
WHERE NOT EXISTS (
    SELECT 1 FROM inscripcion i WHERE i.id_usuario = u.id AND i.id_evento = e.id
);

-- ---------------------------------------------------------------------
-- Asistencia (PK id_inscripcion): Ana en el Hackathon
-- ---------------------------------------------------------------------
INSERT INTO asistencia (id_inscripcion, fecha_registro, metodo_verificacion)
SELECT i.id, DATE '2026-11-20', 'Codigo QR'
FROM inscripcion i
JOIN usuario u ON u.id = i.id_usuario
JOIN evento e  ON e.id = i.id_evento
WHERE u.correo = 'ana.martinez@alumno.ipn.mx'
  AND e.nombre = 'Hackathon IPN 2026'
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Insignia otorgada (PK id_usuario, id_insignia): la que da el Hackathon
-- ---------------------------------------------------------------------
INSERT INTO usuario_insignia (id_usuario, id_insignia, fecha_obtencion)
SELECT u.id, i.id, DATE '2026-11-20'
FROM usuario u
JOIN insignia i ON i.nombre = 'Hacker'
WHERE u.correo = 'ana.martinez@alumno.ipn.mx'
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Resena (tabla usuario_opinion, PK id_usuario, id_evento)
-- ---------------------------------------------------------------------
INSERT INTO usuario_opinion (id_usuario, id_evento, calificacion, comentario)
SELECT u.id, e.id, 5, 'Excelente organizacion y retos muy interesantes. Las conferencias fueron lo mejor.'
FROM usuario u
JOIN evento e ON e.nombre = 'Hackathon IPN 2026'
WHERE u.correo = 'ana.martinez@alumno.ipn.mx'
ON CONFLICT DO NOTHING;

COMMIT;
