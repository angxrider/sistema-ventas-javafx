// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.dao;

import com.mycompany.sistemaventas.bd.SesionActual;
import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;

public class PermisoDAO {

    public boolean puedeAccederModulo(String modulo) {
        Usuario u = SesionActual.getUsuario();
        if (u == null || !u.isActivo()) {
            return false;
        }

        String rol = u.getRol();
        if ("Administrador".equalsIgnoreCase(rol)) {
            return true;
        }
        if ("Vendedor".equalsIgnoreCase(rol)) {
            return !modulo.equals("Personas") && !modulo.equals("Empleados");
        }
        if ("Usuario".equalsIgnoreCase(rol)) {
            return modulo.equals("Productos") || modulo.equals("Categorias");
        }
        return false;
    }

    public boolean tienePermisoAccion(String modulo, String accion) {
        Usuario u = SesionActual.getUsuario();
        if (u == null || !u.isActivo() || !puedeAccederModulo(modulo)) {
            return false;
        }

        String rol = u.getRol();
        if ("Administrador".equalsIgnoreCase(rol)) {
            return true;
        }
        if ("Vendedor".equalsIgnoreCase(rol)) {
            return accion.equals("CREAR") || accion.equals("EDITAR");
        }
        return false;
    }

    public boolean puedeEliminar() {
        Usuario u = SesionActual.getUsuario();
        return u != null && u.isActivo() && "Administrador".equalsIgnoreCase(u.getRol());
    }
}
