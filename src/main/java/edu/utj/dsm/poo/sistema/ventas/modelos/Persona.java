/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 *
 *
 * @author Hernandez Virgen Angel Lionel
 */
public abstract class Persona {

    private int id;
    private String nombre;
    private String apellido;
    private String telefono;
    private String rutaImagen;

    public Persona() {
        this.id = 0;
        this.nombre = "";
        this.apellido = "";
        this.telefono = "";
        this.rutaImagen = "";
    }

    /**
     *
     *
     * @param id Identificador único de la persona.
     * @param nombre Nombre de la persona.
     * @param apellido Apellido de la persona.
     */
    public Persona(int id, String nombre, String apellido) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = "";
        this.rutaImagen = "";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Persona persona = (Persona) o;
        return id == persona.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " " + apellido;
    }
}
