/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

/**
 * Clase final que representa un Empleado/Vendedor del sistema.
 * 
 * @author Hernandez Virgen Angel Lionel
 */
public final class Empleado extends Persona {

    private String puesto;
    private double salario;

    /**
     * Constructor vacío.
     */
    public Empleado() {
        super();
        this.puesto = "";
        this.salario = 0.0;
    }

    /**
     * Constructor mínimo indispensable.
     * 
     * @param id ID único del empleado.
     * @param nombre Nombre.
     * @param apellido Apellido.
     * @param puesto Cargo o puesto ocupado.
     */
    public Empleado(int id, String nombre, String apellido, String puesto) {
        super(id, nombre, apellido);
        this.puesto = puesto;
        this.salario = 0.0;
    }

    /**
     * Obtiene el puesto del empleado.
     * @return puesto ocupado.
     */
    public String getPuesto() {
        return puesto;
    }

    /**
     * Establece el puesto del empleado.
     * @param puesto puesto a asignar.
     */
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    /**
     * Obtiene el salario del empleado.
     * @return salario actual.
     */
    public double getSalario() {
        return salario;
    }

    /**
     * Establece el salario del empleado con validación de valor no negativo.
     * @param salario salario a asignar.
     */
    public void setSalario(double salario) {
        if (salario >= 0) {
            this.salario = salario;
        }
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
        return super.toString() + " - " + puesto;
    }
}