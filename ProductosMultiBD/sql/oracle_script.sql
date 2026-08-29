-- =========================================================
-- Script de creación de tabla para Oracle Database
-- =========================================================
-- En Oracle no se "crea" una base de datos como en MySQL/SQL Server;
-- se trabaja sobre un esquema/usuario ya existente. Este script asume
-- que ya se cuenta con un usuario/esquema (por ejemplo PRODUCTOS_APP)
-- conectado mediante SQL*Plus o SQL Developer.

CREATE TABLE PRODUCTO (
    CODIGO      VARCHAR2(20)    NOT NULL,
    NOMBRE      VARCHAR2(100)   NOT NULL,
    DESCRIPCION VARCHAR2(500)   NULL,
    PRECIO      NUMBER(12,2)    NOT NULL,
    CANTIDAD    NUMBER(10)      NOT NULL,
    CONSTRAINT PK_PRODUCTO PRIMARY KEY (CODIGO),
    CONSTRAINT CK_PRODUCTO_PRECIO   CHECK (PRECIO > 0),
    CONSTRAINT CK_PRODUCTO_CANTIDAD CHECK (CANTIDAD >= 0)
);

-- Creación de usuario y permisos de ejemplo (ejecutar como SYSDBA)
-- CREATE USER productos_app IDENTIFIED BY "CambiarEstaClave123!";
-- GRANT CONNECT, RESOURCE TO productos_app;
-- GRANT UNLIMITED TABLESPACE TO productos_app;
