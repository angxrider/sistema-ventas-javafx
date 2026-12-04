/*
 * Hernandez Virgen Angel Lionel
 */
package edu.utj.dsm.poo.sistema.ventas.modelos;

/**
 * Clase final que representa a un Proveedor de productos en el inventario.
 * 
 * @author Hernandez Virgen Angel Lionel
 */
public final class Proveedor extends Persona {

    private String rfc;
    private String empresa;

    /**
     * Constructor vacío.
     */
    public Proveedor() {
        super();
        this.rfc = "";
        this.empresa = "";
    }

    /**
     * Constructor mínimo indispensable.
     * 
     * @param id ID único.
     * @param nombre Nombre de contacto.
     * @param apellido Apellido de contacto.
     * @param rfc Registro Federal de Contribuyentes.
     */
    public Proveedor(int id, String nombre, String apellido, String rfc) {
        super(id, nombre, apellido);
        this.rfc = rfc;
        this.empresa = "";
    }

    /**
     * Obtiene el RFC del proveedor.
     * @return rfc del proveedor.
     */
    public String getRfc() {
        return rfc;
    }

    /**
     * Establece el RFC del proveedor.
     * @param rfc rfc a asignar.
     */
    public void setRfc(String rfc) {
        this.rfc = rfc;
    }

    /**
     * Obtiene la empresa del proveedor.
     * @return nombre de la empresa.
     */
    public String getEmpresa() {
        return empresa;
    }

    /**
     * Establece la empresa del proveedor.
     * @param empresa nombre de la empresa a asignar.
     */
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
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
        return empresa + " (" + super.toString() + ")";
    }
}