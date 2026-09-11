-- Crear y usar la base de datos
CREATE DATABASE IF NOT EXISTS gestion_eventos;
USE gestion_eventos;

-- -----------------------------------------------------
-- Tablas Independientes
-- -----------------------------------------------------

CREATE TABLE USUARIO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) UNIQUE NOT NULL,
    fecha_registro DATE NOT NULL
);

CREATE TABLE INSIGNIA (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    icono VARCHAR(255),
    puntos INT NOT NULL
);

CREATE TABLE CATEGORIA (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT
);

CREATE TABLE EVENTO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NOT NULL,
    estado VARCHAR(50),
    cupo INT,
    lugar VARCHAR(255),
    modalidad VARCHAR(50),
    dificultad VARCHAR(50)
);

-- -----------------------------------------------------
-- Tablas de Relación (Muchos a Muchos)
-- -----------------------------------------------------

CREATE TABLE USUARIO_INSIGNIA (
    id_usuario INT,
    id_insignia INT,
    fecha_obtencion DATE,
    PRIMARY KEY (id_usuario, id_insignia),
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id) ON DELETE CASCADE,
    FOREIGN KEY (id_insignia) REFERENCES INSIGNIA(id) ON DELETE CASCADE
);

CREATE TABLE EVENTO_INSIGNIA (
    id_insignia INT,
    id_evento INT,
    PRIMARY KEY (id_insignia, id_evento),
    FOREIGN KEY (id_insignia) REFERENCES INSIGNIA(id) ON DELETE CASCADE,
    FOREIGN KEY (id_evento) REFERENCES EVENTO(id) ON DELETE CASCADE
);

CREATE TABLE EVENTO_CATEGORIA (
    id_evento INT,
    id_categoria INT,
    PRIMARY KEY (id_evento, id_categoria),
    FOREIGN KEY (id_evento) REFERENCES EVENTO(id) ON DELETE CASCADE,
    FOREIGN KEY (id_categoria) REFERENCES CATEGORIA(id) ON DELETE CASCADE
);

CREATE TABLE USUARIO_OPINION (
    id_usuario INT,
    id_evento INT,
    comentario TEXT,
    calificacion INT,
    PRIMARY KEY (id_usuario, id_evento),
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id) ON DELETE CASCADE,
    FOREIGN KEY (id_evento) REFERENCES EVENTO(id) ON DELETE CASCADE
);

-- -----------------------------------------------------
-- Tablas Dependientes (Transaccionales)
-- -----------------------------------------------------

CREATE TABLE INSCRIPCION (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT,
    id_evento INT,
    fecha_inscripcion DATE,
    estado VARCHAR(50),
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id) ON DELETE CASCADE,
    FOREIGN KEY (id_evento) REFERENCES EVENTO(id) ON DELETE CASCADE
);

CREATE TABLE EVIDENCIA (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_inscripcion INT,
    tipo VARCHAR(50),
    url VARCHAR(255),
    descripcion TEXT,
    fecha_subida DATE,
    FOREIGN KEY (id_inscripcion) REFERENCES INSCRIPCION(id) ON DELETE CASCADE
);

CREATE TABLE ASISTENCIA (
    id_inscripcion INT PRIMARY KEY,
    fecha_registro DATE,
    metodo_verificacion VARCHAR(100),
    FOREIGN KEY (id_inscripcion) REFERENCES INSCRIPCION(id) ON DELETE CASCADE
);


-- POBLANDO BASE DE DATOS
-- Insertar USUARIOS
INSERT INTO USUARIO (nombre, apellido, correo, fecha_registro) VALUES
('Ana', 'García', 'ana.garcia@email.com', '2023-01-15'),
('Carlos', 'López', 'carlos.lopez@email.com', '2023-02-20'),
('María', 'Fernández', 'maria.fer@email.com', '2023-03-10');

-- Insertar INSIGNIAS
INSERT INTO INSIGNIA (nombre, descripcion, icono, puntos) VALUES
('Pionero', 'Otorgada por asistir al primer evento', 'icono_pionero.png', 50),
('Colaborador', 'Otorgada por subir 5 evidencias', 'icono_colab.png', 100),
('Maestro', 'Otorgada por asistir a 10 eventos', 'icono_maestro.png', 300);

-- Insertar CATEGORÍAS
INSERT INTO CATEGORIA (nombre, descripcion) VALUES
('Tecnología', 'Eventos relacionados con software, hardware e innovación'),
('Salud', 'Eventos sobre bienestar, medicina y nutrición'),
('Deportes', 'Actividades físicas y torneos competitivos');

-- Insertar EVENTOS
INSERT INTO EVENTO (nombre, descripcion, fecha_inicio, fecha_fin, estado, cupo, lugar, modalidad, dificultad) VALUES
('Hackathon 2024', 'Competencia de programación de 24 horas', '2024-05-10 08:00:00', '2024-05-11 08:00:00', 'Activo', 100, 'Centro de Convenciones', 'Presencial', 'Alta'),
('Taller de Nutrición', 'Aprende a comer sano en el día a día', '2024-06-15 10:00:00', '2024-06-15 14:00:00', 'Planificado', 50, 'Auditorio Principal', 'Híbrida', 'Baja'),
('Maratón 10K', 'Carrera anual de la ciudad', '2024-07-20 07:00:00', '2024-07-20 12:00:00', 'Planificado', 500, 'Parque Central', 'Presencial', 'Media');

-- Insertar USUARIO_INSIGNIA
INSERT INTO USUARIO_INSIGNIA (id_usuario, id_insignia, fecha_obtencion) VALUES
(1, 1, '2023-01-20'),
(1, 2, '2023-06-15'),
(2, 1, '2023-02-25');

-- Insertar EVENTO_INSIGNIA
INSERT INTO EVENTO_INSIGNIA (id_insignia, id_evento) VALUES
(1, 1),
(2, 1),
(3, 3);

-- Insertar EVENTO_CATEGORIA
INSERT INTO EVENTO_CATEGORIA (id_evento, id_categoria) VALUES
(1, 1),
(2, 2),
(3, 3);

-- Insertar USUARIO_OPINION
INSERT INTO USUARIO_OPINION (id_usuario, id_evento, comentario, calificacion) VALUES
(1, 1, '¡Excelente evento, muy retador!', 5),
(2, 2, 'Buena información pero empezó un poco tarde.', 4),
(3, 3, 'Me encantó la ruta de la carrera.', 5);

-- Insertar INSCRIPCIONES
INSERT INTO INSCRIPCION (id_usuario, id_evento, fecha_inscripcion, estado) VALUES
(1, 1, '2024-04-01', 'Confirmada'),
(2, 2, '2024-05-10', 'Pendiente'),
(3, 3, '2024-06-01', 'Confirmada');

-- Insertar EVIDENCIAS
INSERT INTO EVIDENCIA (id_inscripcion, tipo, url, descripcion, fecha_subida) VALUES
(1, 'Código', 'github.com/repo/hackathon', 'Repositorio del proyecto final', '2024-05-12'),
(1, 'Foto', 'imagenes.com/foto1.jpg', 'Foto del equipo trabajando', '2024-05-11'),
(3, 'PDF', 'certificados.com/medico.pdf', 'Certificado médico para competir', '2024-06-05');

-- Insertar ASISTENCIAS (Dependen directamente de inscripciones confirmadas/reales)
INSERT INTO ASISTENCIA (id_inscripcion, fecha_registro, metodo_verificacion) VALUES
(1, '2024-05-10', 'Código QR'),
(2, '2024-06-15', 'Lista Manual'),
(3, '2024-07-20', 'Chip RFID');