package com.empresa.productos.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica responsable de abrir conexiones JDBC hacia el motor de base
 * de datos indicado en los {@link ParametrosConexion}.
 *
 * Esta clase es la única que conoce cómo construir una conexión física;
 * el resto de la aplicación solo trabaja contra la interfaz {@code ProductoDAO},
 * por lo que agregar un cuarto motor en el futuro no requeriría tocar la
 * lógica de negocio ni la interfaz gráfica.
 */
public final class ConexionFactory {

    private ConexionFactory() {
    }

    public static Connection obtenerConexion(ParametrosConexion parametros) throws SQLException {
        try {
            Class.forName(parametros.getMotor().getDriver());
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC para "
                    + parametros.getMotor() + ". Verifique que la dependencia esté "
                    + "incluida en el proyecto.", e);
        }

        return DriverManager.getConnection(
                parametros.getUrl(),
                parametros.getUsuario(),
                parametros.getContrasena()
        );
    }
}
