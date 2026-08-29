package com.empresa.productos.dao;

import com.empresa.productos.conexion.ConexionFactory;
import com.empresa.productos.conexion.ParametrosConexion;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Implementación del DAO de Producto para MySQL.
 * Cada operación abre y cierra su propia conexión (try-with-resources
 * en la clase base), lo que evita mantener conexiones abiertas
 * innecesariamente en una aplicación de escritorio.
 */
public class MySQLProductoDAO extends ProductoDAOBase {

    private final ParametrosConexion parametros;

    public MySQLProductoDAO(ParametrosConexion parametros) {
        this.parametros = parametros;
    }

    @Override
    protected Connection obtenerConexion() throws SQLException {
        return ConexionFactory.obtenerConexion(parametros);
    }
}
