/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 * Clase que representa el Detalle o Renglón individual de una Venta.
 * 
 * @author Hernandez Virgen Angel Lionel
 */
public class DetalleVenta {

    private int id;
    private Venta venta;
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    /**
     * Constructor vacío.
     */
    public DetalleVenta() {
        this.id = 0;
        this.venta = null;
        this.producto = null;
        this.cantidad = 0;
        this.precioUnitario = 0.0;
    }

    /**
     * Constructor con atributos indispensables.
     * 
     * @param id ID único del renglón.
     * @param venta Venta asociada.
     * @param producto Producto vendido.
     * @param cantidad Cantidad vendida.
     */
    public DetalleVenta(int id, Venta venta, Producto producto, int cantidad) {
        this.id = id;
        this.venta = venta;
        this.producto = producto;
        setCantidad(cantidad);
        this.precioUnitario = (producto != null) ? producto.getPrecio() : 0.0;
    }

    /**
     * Obtiene el ID del detalle.
     * @return id del renglón.
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el ID del detalle.
     * @param id id a asignar.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la venta asociada.
     * @return venta contenedora.
     */
    public Venta getVenta() {
        return venta;
    }

    /**
     * Establece la venta asociada.
     * @param venta venta a asignar.
     */
    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    /**
     * Obtiene el producto.
     * @return producto del renglón.
     */
    public Producto getProducto() {
        return producto;
    }

    /**
     * Establece el producto y actualiza el precio unitario predeterminado.
     * @param producto producto a asignar.
     */
    public void setProducto(Producto producto) {
        this.producto = producto;
        if (producto != null) {
            this.precioUnitario = producto.getPrecio();
        }
    }

    /**
     * Obtiene la cantidad vendida.
     * @return cantidad.
     */
    public int getCantidad() {
        return cantidad;
    }

    /**
     * Establece la cantidad con validación positiva.
     * @param cantidad cantidad a asignar.
     */
    public void setCantidad(int cantidad) {
        if (cantidad > 0) {
            this.cantidad = cantidad;
        }
    }

    /**
     * Obtiene el precio unitario del momento de la compra.
     * @return precio unitario.
     */
    public double getPrecioUnitario() {
        return precioUnitario;
    }

    /**
     * Establece el precio unitario validando que no sea negativo.
     * @param precioUnitario precio a asignar.
     */
    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario >= 0) {
            this.precioUnitario = precioUnitario;
        }
    }

    /**
     * Calcula el subtotal multiplicando cantidad por precio unitario.
     * @return subtotal resultante del detalle.
     */
    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetalleVenta que = (DetalleVenta) o;
        return id == que.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DetalleVenta{id=" + id + ", ventaId=" + (venta != null ? venta.getId() : 0) + ", producto=" + producto + ", cantidad=" + cantidad + ", precioUnitario=" + precioUnitario + ", subtotal=" + getSubtotal() + "}";
    }
}