-- =========================================================
-- Script de creación de base de datos y tabla para
-- Microsoft SQL Server
-- =========================================================

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'productos_db')
BEGIN
    CREATE DATABASE productos_db;
END
GO

USE productos_db;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'PRODUCTO')
BEGIN
    CREATE TABLE PRODUCTO (
        CODIGO      VARCHAR(20)     NOT NULL,
        NOMBRE      VARCHAR(100)    NOT NULL,
        DESCRIPCION VARCHAR(500)    NULL,
        PRECIO      DECIMAL(12,2)   NOT NULL,
        CANTIDAD    INT             NOT NULL,
        CONSTRAINT PK_PRODUCTO PRIMARY KEY (CODIGO),
        CONSTRAINT CK_PRODUCTO_PRECIO   CHECK (PRECIO > 0),
        CONSTRAINT CK_PRODUCTO_CANTIDAD CHECK (CANTIDAD >= 0)
    );
END
GO

-- Inicio de sesión y usuario de ejemplo para la aplicación
-- CREATE LOGIN app_productos WITH PASSWORD = 'CambiarEstaClave123!';
-- CREATE USER app_productos FOR LOGIN app_productos;
-- ALTER ROLE db_datareader ADD MEMBER app_productos;
-- ALTER ROLE db_datawriter ADD MEMBER app_productos;
