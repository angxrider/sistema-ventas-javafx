//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Categoria;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TUF
 */
public class ProductoDAO {

    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.codigo, p.nombre, p.precio, p.stock, p.ruta_imagen, "
                + "c.id AS cat_id, c.nombre AS cat_nombre, c.descripcion AS cat_desc "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id ORDER BY p.id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria cat = new Categoria(rs.getInt("cat_id"), rs.getString("cat_nombre"));
                cat.setDescripcion(rs.getString("cat_desc"));

                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("precio")
                );
                p.setStock(rs.getInt("stock"));
                p.setCategoria(cat);
                p.setRutaImagen(rs.getString("ruta_imagen"));
                lista.add(p);
            }
        }
        return lista;
    }

    public boolean insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (id, codigo, nombre, precio, stock, id_categoria, ruta_imagen) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getCodigo());
            ps.setString(3, p.getNombre());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setInt(6, p.getCategoria().getId());
            ps.setString(7, p.getRutaImagen());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, precio = ?, stock = ?, id_categoria = ?, ruta_imagen = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getCategoria().getId());
            ps.setString(6, p.getRutaImagen());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
