package com.empresa.productos.dao;

import com.empresa.productos.exception.ProductoException;
import com.empresa.productos.model.Producto;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato único que deben cumplir todas las implementaciones de acceso
 * a datos, sin importar el motor de base de datos utilizado.
 *
 * Gracias a esta interfaz, la capa de interfaz gráfica (MainFrame) y la
 * lógica de negocio nunca dependen directamente de MySQL, SQL Server u
 * Oracle: solo conocen "un ProductoDAO", lo que permite intercambiar el
 * motor en tiempo de ejecución sin modificar el resto del sistema.
 */
public interface ProductoDAO {

    /**
     * Inserta un nuevo producto. Debe validar previamente que el código
     * no exista para evitar duplicidad.
     */
    void insertar(Producto producto) throws SQLException, ProductoException;

    /**
     * Actualiza los datos de un producto ya existente, identificado por su código.
     */
    void actualizar(Producto producto) throws SQLException, ProductoException;

    /**
     * Elimina un producto según su código.
     */
    void eliminar(String codigo) throws SQLException, ProductoException;

    /**
     * Busca un producto por su código. Devuelve null si no existe.
     */
    Producto buscarPorCodigo(String codigo) throws SQLException;

    /**
     * Devuelve todos los productos registrados, ordenados por código.
     */
    List<Producto> listarTodos() throws SQLException;

    /**
     * Indica si ya existe un producto con el código dado.
     */
    boolean existeCodigo(String codigo) throws SQLException;
}
