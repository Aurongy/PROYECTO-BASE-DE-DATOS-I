package com.empresa.productos.dao;

import com.empresa.productos.conexion.MotorBD;
import com.empresa.productos.conexion.ParametrosConexion;

/**
 * Fábrica que entrega la implementación de ProductoDAO correspondiente
 * al motor de base de datos elegido por el usuario en la interfaz.
 *
 * Este es el punto central del patrón "Factory + Strategy" que permite
 * que la aplicación trabaje con múltiples SGBD sin modificar la lógica
 * del sistema: el resto del código solo conoce la interfaz ProductoDAO.
 */
public final class ProductoDAOFactory {

    private ProductoDAOFactory() {
    }

    public static ProductoDAO crearDAO(ParametrosConexion parametros) {
        MotorBD motor = parametros.getMotor();
        switch (motor) {
            case MYSQL:
                return new MySQLProductoDAO(parametros);
            case SQLSERVER:
                return new SQLServerProductoDAO(parametros);
            case ORACLE:
                return new OracleProductoDAO(parametros);
            default:
                throw new IllegalArgumentException("Motor de base de datos no soportado: " + motor);
        }
    }
}
