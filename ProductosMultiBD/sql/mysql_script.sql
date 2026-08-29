-- =========================================================
-- Script de creación de base de datos y tabla para MySQL
-- =========================================================

CREATE DATABASE IF NOT EXISTS productos_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE productos_db;

CREATE TABLE IF NOT EXISTS PRODUCTO (
    CODIGO      VARCHAR(20)     NOT NULL,
    NOMBRE      VARCHAR(100)    NOT NULL,
    DESCRIPCION VARCHAR(500)    NULL,
    PRECIO      DECIMAL(12,2)   NOT NULL,
    CANTIDAD    INT             NOT NULL,
    CONSTRAINT PK_PRODUCTO PRIMARY KEY (CODIGO),
    CONSTRAINT CK_PRODUCTO_PRECIO   CHECK (PRECIO > 0),
    CONSTRAINT CK_PRODUCTO_CANTIDAD CHECK (CANTIDAD >= 0)
);

-- Usuario de ejemplo para la aplicación (ajustar host/contraseña según necesidad)
-- CREATE USER 'app_productos'@'%' IDENTIFIED BY 'CambiarEstaClave123!';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON productos_db.* TO 'app_productos'@'%';
-- FLUSH PRIVILEGES;
