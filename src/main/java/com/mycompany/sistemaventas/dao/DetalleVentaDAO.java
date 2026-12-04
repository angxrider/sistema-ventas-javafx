//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.DetalleVenta;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
import edu.utj.dsm.poo.sistema.ventas.modelos.Venta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class DetalleVentaDAO {

    public List<DetalleVenta> listar() throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT d.id, d.id_venta, d.cantidad, d.precio_unitario, "
                + "p.id AS prod_id, p.codigo, p.nombre, p.precio "
                + "FROM detalle_venta d INNER JOIN productos p ON d.id_producto = p.id ORDER BY d.id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = new Venta();
                v.setId(rs.getInt("id_venta"));

                Producto p = new Producto(rs.getInt("prod_id"), rs.getString("codigo"), rs.getString("nombre"), rs.getDouble("precio"));
                DetalleVenta dv = new DetalleVenta(rs.getInt("id"), v, p, rs.getInt("cantidad"));
                dv.setPrecioUnitario(rs.getDouble("precio_unitario"));
                lista.add(dv);
            }
        }
        return lista;
    }

    public boolean insertar(DetalleVenta dv) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id, id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dv.getId());
            ps.setInt(2, dv.getVenta().getId());
            ps.setInt(3, dv.getProducto().getId());
            ps.setInt(4, dv.getCantidad());
            ps.setDouble(5, dv.getPrecioUnitario());
            ps.setDouble(6, dv.getSubtotal());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(DetalleVenta dv) throws SQLException {
        String sql = "UPDATE detalle_venta SET id_venta = ?, id_producto = ?, cantidad = ?, precio_unitario = ?, subtotal = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dv.getVenta().getId());
            ps.setInt(2, dv.getProducto().getId());
            ps.setInt(3, dv.getCantidad());
            ps.setDouble(4, dv.getPrecioUnitario());
            ps.setDouble(5, dv.getSubtotal());
            ps.setInt(6, dv.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM detalle_venta WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
