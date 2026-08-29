package com.empresa.productos.exception;

/**
 * Excepción de negocio para la entidad Producto.
 * Se utiliza para representar errores de validación o de reglas de negocio
 * (por ejemplo, código de producto duplicado) sin exponer detalles internos
 * de la base de datos al usuario final.
 */
public class ProductoException extends Exception {

    public ProductoException(String mensaje) {
        super(mensaje);
    }

    public ProductoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
