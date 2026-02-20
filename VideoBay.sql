-- =====================================================
-- ELIMINAR BASE DE DATOS SI EXISTE
-- =====================================================
DROP DATABASE IF EXISTS VideoBay;

-- =====================================================
-- CREAR BASE DE DATOS
-- =====================================================
CREATE DATABASE VideoBay
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE VideoBay;

-- =====================================================
-- TABLA: usuarios
-- =====================================================
CREATE TABLE usuarios (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          nombre VARCHAR(50) NOT NULL,
                          mail VARCHAR(100) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          fecha_nacimiento DATE NOT NULL
);

-- =====================================================
-- TABLA: video
-- =====================================================
CREATE TABLE video (
                       id_video INT AUTO_INCREMENT PRIMARY KEY,
                       titulo VARCHAR(150) NOT NULL,
                       tipo ENUM('MOVIE', 'VIDEOGAME') NOT NULL,
                       imdb_code VARCHAR(20) UNIQUE,
                       game_serial VARCHAR(50) UNIQUE,
                       video_url VARCHAR(255),
                       precio_compra DECIMAL(10,2) NOT NULL,
                       precio_venta DECIMAL(10,2) NOT NULL,
                       stock INT NOT NULL DEFAULT 0,
                       CONSTRAINT chk_tipo_video CHECK (
                           (tipo = 'MOVIE' AND imdb_code IS NOT NULL AND game_serial IS NULL)
                               OR
                           (tipo = 'VIDEOGAME' AND game_serial IS NOT NULL AND imdb_code IS NULL)
                           )
);

-- =====================================================
-- TABLA: transacciones
-- =====================================================
CREATE TABLE transacciones (
                               id_transaccion INT AUTO_INCREMENT PRIMARY KEY,
                               id_usuario INT NOT NULL,
                               id_video INT NOT NULL,
                               tipo ENUM('COMPRA','VENTA') NOT NULL,
                               fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
                               cantidad INT NOT NULL DEFAULT 1,
                               CONSTRAINT fk_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id) ON DELETE CASCADE,
                               CONSTRAINT fk_video FOREIGN KEY (id_video) REFERENCES video(id_video)
);

-- =====================================================
-- DATOS INICIALES
-- =====================================================

-- Usuarios
INSERT INTO usuarios (nombre, mail, password, fecha_nacimiento) VALUES
                                                                    ('Art', 'admin@videobay.com', '1234', '2003-03-03'),
                                                                    ('Laura', 'wife@videobay.com', '1234', '2002-08-08'),
                                                                    ('Atenea', 'atena@mail.com', 'pass123', '2000-05-15');

-- Videos
INSERT INTO video (titulo, tipo, imdb_code, game_serial, video_url, precio_compra, precio_venta, stock) VALUES
                                                                                                            ('Mad God', 'MOVIE', 'tt15090124', NULL, 'https://vidsrc-embed.ru/embed/movie/tt15090124', 4.50, 20.00, 2),
                                                                                                            ('964 Pinocchio', 'MOVIE', 'tt0225009', NULL, 'https://vidsrc-embed.ru/embed/movie/tt0225009', 3.50, 15.00, 3),
                                                                                                            ('Ponyo', 'MOVIE', 'tt0876563', NULL, 'https://vidsrc-embed.ru/embed/movie/tt0876563', 3.50, 12.00, 8),
                                                                                                            ('Bloodborne', 'VIDEOGAME', NULL, 'CUSA03173', NULL, 10.00, 22.00, 9);

-- Transacciones
INSERT INTO transacciones (id_usuario, id_video, tipo, fecha, cantidad) VALUES
                                                                            (1, 1, 'COMPRA', CURDATE(), 1),
                                                                            (1, 2, 'VENTA', CURDATE(), 2);