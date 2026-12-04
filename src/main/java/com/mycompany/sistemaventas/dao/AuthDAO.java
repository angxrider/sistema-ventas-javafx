//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.ConexionBD;
import com.mycompany.sistemaventas.bd.SesionActual;
import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class AuthDAO {

    public Usuario iniciarSesion(String identificador, String password) throws SQLException {
        String sql = "SELECT id_usuario, correo, password, nombre_completo, rol, activo "
                + "FROM usuarios "
                + "WHERE (CAST(id_usuario AS CHAR) = ? OR correo = ?) "
                + "AND password = ? AND activo = 1";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificador.trim());
            ps.setString(2, identificador.trim());
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("correo"),
                            rs.getString("password"),
                            rs.getString("nombre_completo"),
                            rs.getString("rol"),
                            rs.getBoolean("activo")
                    );
                    SesionActual.iniciarSesion(u);
                    return u;
                }
            }
        }
        return null;
    }

    public boolean esCuentaInactiva(String identificador, String password) throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios "
                + "WHERE (CAST(id_usuario AS CHAR) = ? OR correo = ?) "
                + "AND password = ? AND activo = 0";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificador.trim());
            ps.setString(2, identificador.trim());
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void cerrarSesion() {
        SesionActual.cerrarSesion();
    }
}
