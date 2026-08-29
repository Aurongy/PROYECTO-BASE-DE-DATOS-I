package com.empresa.productos.dao;

import com.empresa.productos.conexion.ConexionFactory;
import com.empresa.productos.conexion.ParametrosConexion;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Implementación del DAO de Producto para Microsoft SQL Server.
 */
public class SQLServerProductoDAO extends ProductoDAOBase {

    private final ParametrosConexion parametros;

    public SQLServerProductoDAO(ParametrosConexion parametros) {
        this.parametros = parametros;
    }

    @Override
    protected Connection obtenerConexion() throws SQLException {
        return ConexionFactory.obtenerConexion(parametros);
    }
}
