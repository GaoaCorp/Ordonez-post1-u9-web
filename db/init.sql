-- =====================================================================
-- Post-Contenido 1 - Unidad 9: Seguridad en Aplicaciones Web
-- Script de inicializacion de base de datos MySQL
--
-- Crea la base de datos, el usuario de aplicacion y siembra el usuario
-- ADMIN inicial necesario para probar la autorizacion por rol.
--
-- Ejecutar como root:
--   mysql -u root -p < db/init.sql
-- =====================================================================

-- 1) Base de datos
CREATE DATABASE IF NOT EXISTS estudiantes_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 2) Usuario de la aplicacion (mismo que el Post-Contenido de la Unidad 8)
CREATE USER IF NOT EXISTS 'appuser'@'localhost' IDENTIFIED BY 'apppass';
GRANT ALL PRIVILEGES ON estudiantes_db.* TO 'appuser'@'localhost';
FLUSH PRIVILEGES;

USE estudiantes_db;

-- 3) Tabla "usuarios"
-- Nota: Hibernate la creara automaticamente con ddl-auto=update,
--       pero la dejamos aqui como referencia y para usuarios que
--       prefieran crearla manualmente.
CREATE TABLE IF NOT EXISTS usuarios (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100)  NOT NULL,
    email        VARCHAR(150)  NOT NULL UNIQUE,
    contrasenia  VARCHAR(255)  NOT NULL,   -- BCrypt produce 60 chars; reservamos mas
    rol          VARCHAR(20)   NOT NULL,   -- "ROLE_ADMIN" o "ROLE_USER"
    activo       TINYINT(1)    NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 4) Usuario ADMIN inicial
-- Credenciales de prueba:
--   Email:       admin@universidad.edu
--   Contrasenia: admin123
-- El hash fue generado con BCryptPasswordEncoder(12) - factor 12.
INSERT INTO usuarios (nombre, email, contrasenia, rol, activo)
SELECT 'Administrador',
       'admin@universidad.edu',
       '$2a$12$YZff9jux9Na.fbkuCN.QyuJ3QXOdjClr0YkqyAJqAl/P/sNpTH37S',
       'ROLE_ADMIN',
       1
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'admin@universidad.edu'
);
