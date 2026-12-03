CREATE DATABASE IF NOT EXISTS inmobiliaria CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE inmobiliaria;

CREATE TABLE IF NOT EXISTS propietario (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(80)  NOT NULL,
    telefono        VARCHAR(9)   NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    PRIMARY KEY (rut)
);

CREATE TABLE IF NOT EXISTS propiedad (
    codigo               VARCHAR(8)  NOT NULL,
    tipo                 VARCHAR(20) NOT NULL,
    titulo               VARCHAR(60) NOT NULL,
    habitaciones         INT         NOT NULL,
    banos                INT         NOT NULL,
    gama                 VARCHAR(20) NOT NULL,
    estado_fisico        VARCHAR(20) NOT NULL,
    rut_propietario      VARCHAR(12) NOT NULL,
    cantidad_pisos       INT         NULL,
    tipo_estacionamiento VARCHAR(25) NULL,
    superficie_m2        INT         NULL,
    tiene_quincho        BOOLEAN     NULL,
    PRIMARY KEY (codigo),
    FOREIGN KEY (rut_propietario) REFERENCES propietario (rut)
);

INSERT IGNORE INTO propietario (rut, nombre_completo, telefono, correo) VALUES
('15432890-4', 'Camila Rojas Valenzuela', '987654321', 'camila.rojas@correo.cl'),
('12987654-9', 'Rodrigo Muñoz Contreras', '912345678', 'rmunoz@correo.cl');

INSERT IGNORE INTO propiedad (codigo, tipo, titulo, habitaciones, banos, gama, estado_fisico, rut_propietario, cantidad_pisos, tipo_estacionamiento, superficie_m2, tiene_quincho) VALUES
('VIV-1024', 'Casa Urbana', 'Casa Vista al Mar', 3, 2, 'Alta', 'Como Nueva', '15432890-4', 2, 'Techado', NULL, NULL),
('VIV-3580', 'Parcela', 'Parcela Los Aromos', 4, 3, 'Media', 'Buen Estado', '12987654-9', NULL, NULL, 2000, TRUE),
('VIV-2105', 'Casa Urbana', 'Casa Parque Central', 3, 1, 'Económica', 'Para Remodelar', '15432890-4', 1, 'Descubierto', NULL, NULL);
