//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.bd;

import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;

/**
 *
 * @author TUF
 */
public class SesionActual {

    private static Usuario usuarioLogueado;

    public static void iniciarSesion(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    public static Usuario getUsuario() {
        return usuarioLogueado;
    }

    public static void cerrarSesion() {
        usuarioLogueado = null;
    }

    public static boolean haySesion() {
        return usuarioLogueado != null;
    }
}
