package com.empresa.productos.conexion;

/**
 * Agrupa los datos de conexión introducidos por el usuario en la interfaz
 * (host, puerto, nombre de base de datos, usuario y contraseña) para un
 * motor de base de datos determinado.
 */
public class ParametrosConexion {

    private final MotorBD motor;
    private final String host;
    private final String puerto;
    private final String baseDatos;
    private final String usuario;
    private final String contrasena;

    public ParametrosConexion(MotorBD motor, String host, String puerto,
                               String baseDatos, String usuario, String contrasena) {
        this.motor = motor;
        this.host = host;
        this.puerto = puerto;
        this.baseDatos = baseDatos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    public MotorBD getMotor() {
        return motor;
    }

    public String getHost() {
        return host;
    }

    public String getPuerto() {
        return puerto;
    }

    public String getBaseDatos() {
        return baseDatos;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public String getUrl() {
        return motor.construirUrl(host, puerto, baseDatos);
    }
}
