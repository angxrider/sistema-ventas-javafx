//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Compra;
import edu.utj.dsm.poo.sistema.ventas.modelos.DetalleCompra;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class DetalleCompraDAO {

    public List<DetalleCompra> listar() throws SQLException {
        List<DetalleCompra> lista = new ArrayList<>();
        String sql = "SELECT d.id, d.id_compra, d.cantidad, d.precio_compra, "
                + "p.id AS prod_id, p.codigo, p.nombre, p.precio "
                + "FROM detalle_compra d INNER JOIN productos p ON d.id_producto = p.id ORDER BY d.id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Compra c = new Compra();
                c.setId(rs.getInt("id_compra"));

                Producto p = new Producto(rs.getInt("prod_id"), rs.getString("codigo"), rs.getString("nombre"), rs.getDouble("precio"));
                DetalleCompra dc = new DetalleCompra(rs.getInt("id"), c, p, rs.getInt("cantidad"), rs.getDouble("precio_compra"));
                lista.add(dc);
            }
        }
        return lista;
    }

    public boolean insertar(DetalleCompra dc) throws SQLException {
        String sql = "INSERT INTO detalle_compra (id, id_compra, id_producto, cantidad, precio_compra, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dc.getId());
            ps.setInt(2, dc.getCompra().getId());
            ps.setInt(3, dc.getProducto().getId());
            ps.setInt(4, dc.getCantidad());
            ps.setDouble(5, dc.getPrecioCompra());
            ps.setDouble(6, dc.getSubtotal());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(DetalleCompra dc) throws SQLException {
        String sql = "UPDATE detalle_compra SET id_compra = ?, id_producto = ?, cantidad = ?, precio_compra = ?, subtotal = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dc.getCompra().getId());
            ps.setInt(2, dc.getProducto().getId());
            ps.setInt(3, dc.getCantidad());
            ps.setDouble(4, dc.getPrecioCompra());
            ps.setDouble(5, dc.getSubtotal());
            ps.setInt(6, dc.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM detalle_compra WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
