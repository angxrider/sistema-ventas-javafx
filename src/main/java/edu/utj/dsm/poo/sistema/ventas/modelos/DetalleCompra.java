/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 * Clase que representa el Renglón o Detalle de una Orden de Compra.
 * 
 * @author Hernandez Virgen Angel Lionel
 */
public class DetalleCompra {

    private int id;
    private Compra compra;
    private Producto producto;
    private int cantidad;
    private double precioCompra;

    /**
     * Constructor vacío.
     */
    public DetalleCompra() {
        this.id = 0;
        this.compra = null;
        this.producto = null;
        this.cantidad = 0;
        this.precioCompra = 0.0;
    }

    /**
     * Constructor mínimo indispensable.
     * 
     * @param id ID único del renglón.
     * @param compra Compra asociada.
     * @param producto Producto reabastecido.
     * @param cantidad Cantidad comprada.
     * @param precioCompra Costo unitario de compra.
     */
    public DetalleCompra(int id, Compra compra, Producto producto, int cantidad, double precioCompra) {
        this.id = id;
        this.compra = compra;
        this.producto = producto;
        setCantidad(cantidad);
        setPrecioCompra(precioCompra);
    }

    /**
     * Obtiene el ID del detalle de compra.
     * @return id del renglón.
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el ID del detalle de compra.
     * @param id id a asignar.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la compra asociada.
     * @return compra contenedora.
     */
    public Compra getCompra() {
        return compra;
    }

    /**
     * Establece la compra asociada.
     * @param compra compra a asignar.
     */
    public void setCompra(Compra compra) {
        this.compra = compra;
    }

    /**
     * Obtiene el producto.
     * @return producto reabastecido.
     */
    public Producto getProducto() {
        return producto;
    }

    /**
     * Establece el producto.
     * @param producto producto a asignar.
     */
    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    /**
     * Obtiene la cantidad comprada.
     * @return cantidad.
     */
    public int getCantidad() {
        return cantidad;
    }

    /**
     * Establece la cantidad comprobando valor positivo.
     * @param cantidad cantidad a asignar.
     */
    public void setCantidad(int cantidad) {
        if (cantidad > 0) {
            this.cantidad = cantidad;
        }
    }

    /**
     * Obtiene el precio de compra unitario.
     * @return precio de compra.
     */
    public double getPrecioCompra() {
        return precioCompra;
    }

    /**
     * Establece el precio de compra unitario.
     * @param precioCompra precio a asignar.
     */
    public void setPrecioCompra(double precioCompra) {
        if (precioCompra >= 0) {
            this.precioCompra = precioCompra;
        }
    }

    /**
     * Calcula el subtotal de compra multiplicando cantidad por precio de compra.
     * @return subtotal de la línea de compra.
     */
    public double getSubtotal() {
        return cantidad * precioCompra;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetalleCompra que = (DetalleCompra) o;
        return id == que.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DetalleCompra{id=" + id + ", compraId=" + (compra != null ? compra.getId() : 0) + ", producto=" + producto + ", cantidad=" + cantidad + ", precioCompra=" + precioCompra + ", subtotal=" + getSubtotal() + "}";
    }
}