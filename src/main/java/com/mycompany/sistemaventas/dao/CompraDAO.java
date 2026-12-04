//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Compra;
import edu.utj.dsm.poo.sistema.ventas.modelos.Proveedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class CompraDAO {

    public List<Compra> listar() throws SQLException {
        List<Compra> lista = new ArrayList<>();
        String sql = "SELECT c.id, c.total, c.fecha, "
                + "p.id AS prov_id, p.nombre, p.apellido, p.rfc, p.empresa "
                + "FROM compras c INNER JOIN proveedores p ON c.id_proveedor = p.id ORDER BY c.id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor prov = new Proveedor(rs.getInt("prov_id"), rs.getString("nombre"), rs.getString("apellido"), rs.getString("rfc"));
                prov.setEmpresa(rs.getString("empresa"));
                Compra c = new Compra(rs.getInt("id"), prov);
                c.setTotal(rs.getDouble("total"));
                Timestamp ts = rs.getTimestamp("fecha");
                if (ts != null) {
                    c.setFecha(new java.util.Date(ts.getTime()));
                }
                lista.add(c);
            }
        }
        return lista;
    }

    public boolean insertar(Compra c) throws SQLException {
        String sql = "INSERT INTO compras (id, id_proveedor, total) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getId());
            ps.setInt(2, c.getProveedor().getId());
            ps.setDouble(3, c.getTotal());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Compra c) throws SQLException {
        String sql = "UPDATE compras SET id_proveedor = ?, total = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getProveedor().getId());
            ps.setDouble(2, c.getTotal());
            ps.setInt(3, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM compras WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
