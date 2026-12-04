/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Date;
import java.util.Objects;

/**
 * Clase que representa el Registro de Abastecimiento/Compra a Proveedor.
 * 
 * @author Hernandez Virgen Angel Lionel
 */
public class Compra {

    private int id;
    private Date fecha;
    private Proveedor proveedor;
    private double total;

    /**
     * Constructor vacío.
     */
    public Compra() {
        this.id = 0;
        this.fecha = new Date();
        this.proveedor = null;
        this.total = 0.0;
    }

    /**
     * Constructor con atributos mínimos indispensable.
     * 
     * @param id ID de la compra.
     * @param proveedor Proveedor que abastece.
     */
    public Compra(int id, Proveedor proveedor) {
        this.id = id;
        this.fecha = new Date();
        this.proveedor = proveedor;
        this.total = 0.0;
    }

    /**
     * Obtiene el ID de la compra.
     * @return id de la compra.
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el ID de la compra.
     * @param id id a asignar.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la fecha de compra.
     * @return fecha.
     */
    public Date getFecha() {
        return fecha;
    }

    /**
     * Establece la fecha de compra.
     * @param fecha fecha a asignar.
     */
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene el proveedor asociado.
     * @return proveedor.
     */
    public Proveedor getProveedor() {
        return proveedor;
    }

    /**
     * Establece el proveedor asociado.
     * @param proveedor proveedor a asignar.
     */
    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    /**
     * Obtiene el total de la orden de compra.
     * @return total acumulado.
     */
    public double getTotal() {
        return total;
    }

    /**
     * Establece el total comprobando valor positivo.
     * @param total total a asignar.
     */
    public void setTotal(double total) {
        if (total >= 0) {
            this.total = total;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Compra compra = (Compra) o;
        return id == compra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Compra{id=" + id + ", fecha=" + fecha + ", proveedor=" + proveedor + ", total=" + total + "}";
    }
}