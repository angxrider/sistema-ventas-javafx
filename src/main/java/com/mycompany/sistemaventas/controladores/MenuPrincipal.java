// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.SesionActual;
import com.mycompany.sistemaventas.dao.AuthDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MenuPrincipal implements Initializable {

    @FXML
    private BorderPane panelPrincipal;
    @FXML
    private Label lblUsuarioActivo;

    @FXML
    private Button btnPersonas;
    @FXML
    private Button btnClientes;
    @FXML
    private Button btnEmpleados;
    @FXML
    private Button btnProveedores;
    @FXML
    private Button btnProductos;
    @FXML
    private Button btnCategorias;
    @FXML
    private Button btnVentas;
    @FXML
    private Button btnDetalleVenta;
    @FXML
    private Button btnCompras;
    @FXML
    private Button btnDetalleCompra;

    private final PermisoDAO permisoDAO = new PermisoDAO();
    private final AuthDAO authDAO = new AuthDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Usuario u = SesionActual.getUsuario();
        if (u != null && lblUsuarioActivo != null) {
            lblUsuarioActivo.setText("Usuario: " + u.getNombreCompleto() + "  |  Rol: " + u.getRol());
        }
        aplicarPermisosMenu();
    }

    private void aplicarPermisosMenu() {
        btnPersonas.setDisable(!permisoDAO.puedeAccederModulo("Personas"));
        btnClientes.setDisable(!permisoDAO.puedeAccederModulo("Clientes"));
        btnEmpleados.setDisable(!permisoDAO.puedeAccederModulo("Empleados"));
        btnProveedores.setDisable(!permisoDAO.puedeAccederModulo("Proveedores"));
        btnProductos.setDisable(!permisoDAO.puedeAccederModulo("Productos"));
        btnCategorias.setDisable(!permisoDAO.puedeAccederModulo("Categorias"));
        btnVentas.setDisable(!permisoDAO.puedeAccederModulo("Ventas"));
        btnDetalleVenta.setDisable(!permisoDAO.puedeAccederModulo("DetalleVenta"));
        btnCompras.setDisable(!permisoDAO.puedeAccederModulo("Compras"));
        btnDetalleCompra.setDisable(!permisoDAO.puedeAccederModulo("DetalleCompra"));
    }

    @FXML
    void cerrarSesion(ActionEvent event) {
        try {
            authDAO.cerrarSesion();
            Parent root = FXMLLoader.load(getClass().getResource("/edu/utj/dsm/poo/sistema/ventas/Login/Login.fxml"));
            Stage stageLogin = new Stage();
            stageLogin.setTitle("Iniciar Sesión - Sistema de Ventas");
            stageLogin.setResizable(false);
            stageLogin.setScene(new Scene(root, 420, 440));
            stageLogin.show();

            Stage stageActual = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stageActual.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cargarVista(String paqueteEntidad, String archivoFxml) {
        try {
            String ruta = "/edu/utj/dsm/poo/sistema/ventas/" + paqueteEntidad + "/" + archivoFxml;
            Parent vista = FXMLLoader.load(getClass().getResource(ruta));
            panelPrincipal.setCenter(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void abrirPersona(ActionEvent event) {
        cargarVista("Persona", "Persona.fxml");
    }

    @FXML
    void abrirCliente(ActionEvent event) {
        cargarVista("Cliente", "Cliente.fxml");
    }

    @FXML
    void abrirEmpleado(ActionEvent event) {
        cargarVista("Empleado", "Empleado.fxml");
    }

    @FXML
    void abrirProveedor(ActionEvent event) {
        cargarVista("Proveedor", "Proveedor.fxml");
    }

    @FXML
    void abrirProducto(ActionEvent event) {
        cargarVista("Producto", "Producto.fxml");
    }

    @FXML
    void abrirCategoria(ActionEvent event) {
        cargarVista("Categoria", "Categoria.fxml");
    }

    @FXML
    void abrirVenta(ActionEvent event) {
        cargarVista("Venta", "Venta.fxml");
    }

    @FXML
    void abrirDetalleVenta(ActionEvent event) {
        cargarVista("DetalleVenta", "DetalleVenta.fxml");
    }

    @FXML
    void abrirCompra(ActionEvent event) {
        cargarVista("Compra", "Compra.fxml");
    }

    @FXML
    void abrirDetalleCompra(ActionEvent event) {
        cargarVista("DetalleCompra", "DetalleCompra.fxml");
    }
}
