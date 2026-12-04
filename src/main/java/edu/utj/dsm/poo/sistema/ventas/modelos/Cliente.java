/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

import java.util.Objects;

/**
 * Clase final que representa un Cliente en el sistema de ventas. No permite
 * derivación posterior al declararse como final.
 *
 * @author Hernandez Virgen Angel Lionel
 */
public final class Cliente extends Persona {

    private String numeroCliente;
    private String direccion;

    /**
     * Constructor vacío sin parámetros.
     */
    public Cliente() {
        super();
        this.numeroCliente = "";
        this.direccion = "";
    }

    /**
     * Constructor con atributos mínimos indispensables.
     *
     * @param id Identificador único.
     * @param nombre Nombre del cliente.
     * @param apellido Apellido del cliente.
     * @param numeroCliente Código/número de cliente.
     */
    public Cliente(int id, String nombre, String apellido, String numeroCliente) {
        super(id, nombre, apellido);
        this.numeroCliente = numeroCliente;
        this.direccion = "";
    }

    /**
     * Obtiene el número del cliente.
     *
     * @return número identificador del cliente.
     */
    public String getNumeroCliente() {
        return numeroCliente;
    }

    /**
     * Establece el número del cliente.
     *
     * @param numeroCliente número a asignar.
     */
    public void setNumeroCliente(String numeroCliente) {
        this.numeroCliente = numeroCliente;
    }

    /**
     * Obtiene la dirección del cliente.
     *
     * @return dirección.
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece la dirección del cliente.
     *
     * @param direccion dirección a asignar.
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + " (" + numeroCliente + ")";
    }
}
