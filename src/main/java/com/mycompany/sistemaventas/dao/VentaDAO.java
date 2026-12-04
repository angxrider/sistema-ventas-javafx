//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Cliente;
import edu.utj.dsm.poo.sistema.ventas.modelos.Empleado;
import edu.utj.dsm.poo.sistema.ventas.modelos.Venta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class VentaDAO {

    public List<Venta> listar() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.id, v.total, v.fecha, "
                + "c.id AS cli_id, c.nombre AS cli_nom, c.apellido AS cli_ape, c.numero_cliente, "
                + "e.id AS emp_id, e.nombre AS emp_nom, e.apellido AS emp_ape, e.puesto "
                + "FROM ventas v "
                + "INNER JOIN clientes c ON v.id_cliente = c.id "
                + "INNER JOIN empleados e ON v.id_empleado = e.id ORDER BY v.id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cli = new Cliente(rs.getInt("cli_id"), rs.getString("cli_nom"), rs.getString("cli_ape"), rs.getString("numero_cliente"));
                Empleado emp = new Empleado(rs.getInt("emp_id"), rs.getString("emp_nom"), rs.getString("emp_ape"), rs.getString("puesto"));
                Venta v = new Venta(rs.getInt("id"), cli, emp);
                v.setTotal(rs.getDouble("total"));
                Timestamp ts = rs.getTimestamp("fecha");
                if (ts != null) {
                    v.setFecha(new java.util.Date(ts.getTime()));
                }
                lista.add(v);
            }
        }
        return lista;
    }

    public boolean insertar(Venta v) throws SQLException {
        String sql = "INSERT INTO ventas (id_cliente, id_empleado, total) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getCliente().getId());
            ps.setInt(2, v.getEmpleado().getId());
            ps.setDouble(3, v.getTotal());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        v.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean actualizar(Venta v) throws SQLException {
        String sql = "UPDATE ventas SET id_cliente = ?, id_empleado = ?, total = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, v.getCliente().getId());
            ps.setInt(2, v.getEmpleado().getId());
            ps.setDouble(3, v.getTotal());
            ps.setInt(4, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM ventas WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
