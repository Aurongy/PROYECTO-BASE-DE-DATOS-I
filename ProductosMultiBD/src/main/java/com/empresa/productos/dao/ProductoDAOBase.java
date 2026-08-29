package com.empresa.productos.dao;

import com.empresa.productos.exception.ProductoException;
import com.empresa.productos.model.Producto;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación base común a los tres motores de base de datos.
 *
 * La sentencias INSERT / UPDATE / DELETE / SELECT que se usan aquí
 * pertenecen al estándar SQL-92 y son compatibles tal cual con MySQL,
 * SQL Server y Oracle, por lo que se centralizan en esta clase para
 * evitar duplicar código de negocio. Las subclases (MySQLProductoDAO,
 * SQLServerProductoDAO, OracleProductoDAO) solo se encargan de indicar
 * cómo se obtiene la conexión hacia su motor específico, y son el lugar
 * donde se agregaría sintaxis propia de cada gestor si en el futuro se
 * necesitara (por ejemplo, MERGE en SQL Server/Oracle o
 * "ON DUPLICATE KEY UPDATE" en MySQL).
 */
public abstract class ProductoDAOBase implements ProductoDAO {

    private static final String TABLA = "PRODUCTO";

    protected abstract Connection obtenerConexion() throws SQLException;

    @Override
    public void insertar(Producto producto) throws SQLException, ProductoException {
        if (existeCodigo(producto.getCodigo())) {
            throw new ProductoException(
                    "Ya existe un producto registrado con el código '" + producto.getCodigo() + "'.");
        }

        String sql = "INSERT INTO " + TABLA
                + " (CODIGO, NOMBRE, DESCRIPCION, PRECIO, CANTIDAD) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getDescripcion());
            ps.setBigDecimal(4, producto.getPrecio());
            ps.setInt(5, producto.getCantidad());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Producto producto) throws SQLException, ProductoException {
        if (!existeCodigo(producto.getCodigo())) {
            throw new ProductoException(
                    "No existe ningún producto con el código '" + producto.getCodigo() + "'.");
        }

        String sql = "UPDATE " + TABLA
                + " SET NOMBRE = ?, DESCRIPCION = ?, PRECIO = ?, CANTIDAD = ? WHERE CODIGO = ?";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setInt(4, producto.getCantidad());
            ps.setString(5, producto.getCodigo());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException, ProductoException {
        if (!existeCodigo(codigo)) {
            throw new ProductoException("No existe ningún producto con el código '" + codigo + "'.");
        }

        String sql = "DELETE FROM " + TABLA + " WHERE CODIGO = ?";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public Producto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT CODIGO, NOMBRE, DESCRIPCION, PRECIO, CANTIDAD FROM " + TABLA
                + " WHERE CODIGO = ?";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        String sql = "SELECT CODIGO, NOMBRE, DESCRIPCION, PRECIO, CANTIDAD FROM " + TABLA
                + " ORDER BY CODIGO";

        List<Producto> productos = new ArrayList<>();

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }

        return productos;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM " + TABLA + " WHERE CODIGO = ?";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto producto = new Producto();
        producto.setCodigo(rs.getString("CODIGO"));
        producto.setNombre(rs.getString("NOMBRE"));
        producto.setDescripcion(rs.getString("DESCRIPCION"));
        BigDecimal precio = rs.getBigDecimal("PRECIO");
        producto.setPrecio(precio);
        producto.setCantidad(rs.getInt("CANTIDAD"));
        return producto;
    }
}
