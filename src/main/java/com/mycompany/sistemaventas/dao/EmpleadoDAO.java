//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Empleado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TUF
 */
public class EmpleadoDAO {

    public List<Empleado> listar() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, telefono, puesto, salario, ruta_imagen FROM empleados ORDER BY id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Empleado e = new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("puesto")
                );
                e.setTelefono(rs.getString("telefono"));
                e.setSalario(rs.getDouble("salario"));
                e.setRutaImagen(rs.getString("ruta_imagen"));
                lista.add(e);
            }
        }
        return lista;
    }

    public boolean insertar(Empleado e) throws SQLException {
        String sql = "INSERT INTO empleados (id, nombre, apellido, telefono, puesto, salario, ruta_imagen) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getId());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getApellido());
            ps.setString(4, e.getTelefono());
            ps.setString(5, e.getPuesto());
            ps.setDouble(6, e.getSalario());
            ps.setString(7, e.getRutaImagen());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Empleado e) throws SQLException {
        String sql = "UPDATE empleados SET nombre = ?, apellido = ?, telefono = ?, puesto = ?, salario = ?, ruta_imagen = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getTelefono());
            ps.setString(4, e.getPuesto());
            ps.setDouble(5, e.getSalario());
            ps.setString(6, e.getRutaImagen());
            ps.setInt(7, e.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM empleados WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
