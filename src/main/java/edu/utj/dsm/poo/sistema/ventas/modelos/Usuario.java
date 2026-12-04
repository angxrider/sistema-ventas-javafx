//Hernandez Virgen Angel Lionel
package edu.utj.dsm.poo.sistema.ventas.modelos;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class Usuario {

    private int idUsuario;
    private String correo;
    private String password;
    private String nombreCompleto;
    private String rol;
    private boolean activo;

    public Usuario() {

    }

    public Usuario(int idUsuario, String correo, String password, String nombreCompleto, String rol, boolean activo) {
        this.idUsuario = idUsuario;
        this.correo = correo;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = activo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
