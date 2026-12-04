/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Date;
import java.util.Objects;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class Venta {

    private int id;
    private Date fecha;
    private Cliente cliente;
    private Empleado empleado;
    private double total;

    public Venta() {
        this.id = 0;
        this.fecha = new Date();
        this.cliente = null;
        this.empleado = null;
        this.total = 0.0;
    }

    /**
     *
     * @param id ID único de la venta.
     * @param cliente Cliente que realiza la compra.
     * @param empleado Empleado que atiende la venta.
     */
    public Venta(int id, Cliente cliente, Empleado empleado) {
        this.id = id;
        this.fecha = new Date();
        this.cliente = cliente;
        this.empleado = empleado;
        this.total = 0.0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        if (total >= 0) {
            this.total = total;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Venta venta = (Venta) o;
        return id == venta.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Venta #" + id + " - Cliente: " + (cliente != null ? cliente.getNombre() : "N/A") + " ($" + total + ")";
    }
}
