/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 * Clase que representa un Producto dentro del inventario del sistema.
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class Producto {

    private int id;
    private String codigo;
    private String nombre;
    private double precio;
    private int stock;
    private Categoria categoria;
    private String rutaImagen;

    /**
     *
     */
    public Producto() {
        this.id = 0;
        this.codigo = "";
        this.nombre = "";
        this.precio = 0.0;
        this.stock = 0;
        this.categoria = null;
        this.rutaImagen = "";
    }

    /**
     *
     * @param id ID único del producto.
     * @param codigo Código único o de barras.
     * @param nombre Nombre descriptivo.
     * @param precio Precio de venta.
     */
    public Producto(int id, String codigo, String nombre, double precio) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        setPrecio(precio);
        this.stock = 0;
        this.categoria = null;
        this.rutaImagen = "";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio >= 0) {
            this.precio = precio;
        }
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock >= 0) {
            this.stock = stock;
        }
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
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
        Producto producto = (Producto) o;
        return id == producto.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " ($" + precio + ")";
    }
}
