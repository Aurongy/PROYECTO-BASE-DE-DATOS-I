package com.empresa.productos.conexion;

/**
 * Enumera los motores de base de datos soportados por la aplicación
 * y centraliza los parámetros por defecto de cada uno (driver, puerto, URL).
 */
public enum MotorBD {

    MYSQL("MySQL", "com.mysql.cj.jdbc.Driver", 3306) {
        @Override
        public String construirUrl(String host, String puerto, String baseDatos) {
            return "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                    + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        }
    },

    SQLSERVER("Microsoft SQL Server", "com.microsoft.sqlserver.jdbc.SQLServerDriver", 1433) {
        @Override
        public String construirUrl(String host, String puerto, String baseDatos) {
            return "jdbc:sqlserver://" + host + ":" + puerto
                    + ";databaseName=" + baseDatos
                    + ";encrypt=false;trustServerCertificate=true";
        }
    },

    ORACLE("Oracle Database", "oracle.jdbc.OracleDriver", 1521) {
        @Override
        public String construirUrl(String host, String puerto, String baseDatos) {
            // baseDatos será el Service Name (ej. FREEPDB1)
            return "jdbc:oracle:thin:@//" + host + ":" + puerto + "/" + baseDatos;
        }
    };

    private final String nombreVisible;
    private final String driver;
    private final int puertoPorDefecto;

    MotorBD(String nombreVisible, String driver, int puertoPorDefecto) {
        this.nombreVisible = nombreVisible;
        this.driver = driver;
        this.puertoPorDefecto = puertoPorDefecto;
    }

    public abstract String construirUrl(String host, String puerto, String baseDatos);

    public String getDriver() {
        return driver;
    }

    public int getPuertoPorDefecto() {
        return puertoPorDefecto;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
