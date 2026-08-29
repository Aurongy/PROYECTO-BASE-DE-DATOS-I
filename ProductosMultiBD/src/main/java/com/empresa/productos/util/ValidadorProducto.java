package com.empresa.productos.util;

import com.empresa.productos.exception.ProductoException;

import java.math.BigDecimal;

/**
 * Reglas de validación de los datos de un producto antes de enviarlos
 * a cualquier base de datos. Se ejecuta siempre, sin importar el motor
 * seleccionado, garantizando que las tres bases reciban información
 * consistente.
 */
public final class ValidadorProducto {

    private static final int LONGITUD_MAX_CODIGO = 20;
    private static final int LONGITUD_MAX_NOMBRE = 100;
    private static final int LONGITUD_MAX_DESCRIPCION = 500;

    private ValidadorProducto() {
    }

    public static void validarCodigo(String codigo) throws ProductoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ProductoException("El código del producto es obligatorio.");
        }
        if (codigo.trim().length() > LONGITUD_MAX_CODIGO) {
            throw new ProductoException("El código no puede tener más de "
                    + LONGITUD_MAX_CODIGO + " caracteres.");
        }
        if (!codigo.trim().matches("^[A-Za-z0-9\\-_]+$")) {
            throw new ProductoException(
                    "El código solo puede contener letras, números, guiones y guiones bajos.");
        }
    }

    public static void validarNombre(String nombre) throws ProductoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ProductoException("El nombre del producto es obligatorio.");
        }
        if (nombre.trim().length() > LONGITUD_MAX_NOMBRE) {
            throw new ProductoException("El nombre no puede tener más de "
                    + LONGITUD_MAX_NOMBRE + " caracteres.");
        }
    }

    public static void validarDescripcion(String descripcion) throws ProductoException {
        if (descripcion != null && descripcion.length() > LONGITUD_MAX_DESCRIPCION) {
            throw new ProductoException("La descripción no puede tener más de "
                    + LONGITUD_MAX_DESCRIPCION + " caracteres.");
        }
    }

    public static BigDecimal validarYConvertirPrecio(String precioTexto) throws ProductoException {
        if (precioTexto == null || precioTexto.trim().isEmpty()) {
            throw new ProductoException("El precio es obligatorio.");
        }
        BigDecimal precio;
        try {
            precio = new BigDecimal(precioTexto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ProductoException("El precio debe ser un valor numérico válido.");
        }
        if (precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ProductoException("El precio debe ser mayor que cero.");
        }
        return precio;
    }

    public static int validarYConvertirCantidad(String cantidadTexto) throws ProductoException {
        if (cantidadTexto == null || cantidadTexto.trim().isEmpty()) {
            throw new ProductoException("La cantidad en existencia es obligatoria.");
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadTexto.trim());
        } catch (NumberFormatException e) {
            throw new ProductoException("La cantidad debe ser un número entero válido.");
        }
        if (cantidad < 0) {
            throw new ProductoException("La cantidad no puede ser negativa.");
        }
        return cantidad;
    }
}
