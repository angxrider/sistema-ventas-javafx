/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class Categoria {

    private int id;
    private String nombre;
    private String descripcion;

    /**
     *
     */
    public Categoria() {
        this.id = 0;
        this.nombre = "";
        this.descripcion = "";
    }

    /**
     *
     * @param id ID de la categoría.
     * @param nombre Nombre de la categoría.
     */
    public Categoria(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = "";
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Categoria categoria = (Categoria) o;
        return id == categoria.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
