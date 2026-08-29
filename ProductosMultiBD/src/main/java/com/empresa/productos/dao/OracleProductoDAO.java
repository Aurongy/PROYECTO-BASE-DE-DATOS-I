package com.empresa.productos.dao;

import com.empresa.productos.conexion.ConexionFactory;
import com.empresa.productos.conexion.ParametrosConexion;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Implementación del DAO de Producto para Oracle Database.
 */
public class OracleProductoDAO extends ProductoDAOBase {

    private final ParametrosConexion parametros;

    public OracleProductoDAO(ParametrosConexion parametros) {
        this.parametros = parametros;
    }

    @Override
    protected Connection obtenerConexion() throws SQLException {
        return ConexionFactory.obtenerConexion(parametros);
    }
}
