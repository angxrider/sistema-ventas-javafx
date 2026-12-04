//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import edu.utj.dsm.poo.sistema.ventas.modelos.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TUF
 */
public class ClienteDAO {

    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, telefono, numero_cliente, direccion, ruta_imagen FROM clientes ORDER BY id";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("numero_cliente")
                );
                c.setTelefono(rs.getString("telefono"));
                c.setDireccion(rs.getString("direccion"));
                c.setRutaImagen(rs.getString("ruta_imagen"));
                lista.add(c);
            }
        }
        return lista;
    }

    public boolean insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, apellido, telefono, numero_cliente, direccion, ruta_imagen) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getNumeroCliente());
            ps.setString(5, c.getDireccion());
            ps.setString(6, c.getRutaImagen());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        c.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, apellido = ?, telefono = ?, numero_cliente = ?, direccion = ?, ruta_imagen = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getNumeroCliente());
            ps.setString(5, c.getDireccion());
            ps.setString(6, c.getRutaImagen());
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
