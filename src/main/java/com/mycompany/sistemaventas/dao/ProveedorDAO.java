//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Proveedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TUF
 */
public class ProveedorDAO {

    public List<Proveedor> listar() throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, telefono, rfc, empresa, ruta_imagen FROM proveedores ORDER BY id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor p = new Proveedor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("rfc")
                );
                p.setTelefono(rs.getString("telefono"));
                p.setEmpresa(rs.getString("empresa"));
                p.setRutaImagen(rs.getString("ruta_imagen"));
                lista.add(p);
            }
        }
        return lista;
    }

    public boolean insertar(Proveedor p) throws SQLException {
        String sql = "INSERT INTO proveedores (id, nombre, apellido, telefono, rfc, empresa, ruta_imagen) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getRfc());
            ps.setString(6, p.getEmpresa());
            ps.setString(7, p.getRutaImagen());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Proveedor p) throws SQLException {
        String sql = "UPDATE proveedores SET nombre = ?, apellido = ?, telefono = ?, rfc = ?, empresa = ?, ruta_imagen = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getRfc());
            ps.setString(5, p.getEmpresa());
            ps.setString(6, p.getRutaImagen());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM proveedores WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

}
