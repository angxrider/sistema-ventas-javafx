//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.AuthDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 *
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class LoginController {

    @FXML
    private TextField txtIdentificador;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblMensaje;

    private final AuthDAO authDAO = new AuthDAO();

    @FXML
    void iniciarSesion(ActionEvent event) {
        String idOCorreo = txtIdentificador.getText().trim();
        String pass = txtPassword.getText();

        if (idOCorreo.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Ingresa tu ID o correo y tu contraseña.");
            return;
        }

        try {
            Usuario usuario = authDAO.iniciarSesion(idOCorreo, pass);

            if (usuario != null) {
                abrirVentanaSegunRol(event, usuario);
            } else if (authDAO.esCuentaInactiva(idOCorreo, pass)) {
                lblMensaje.setText("Acceso denegado: esta cuenta se encuentra inactiva.");
            } else {
                lblMensaje.setText("Credenciales incorrectas. Verifica tus datos.");
            }
        } catch (SQLException e) {
            lblMensaje.setText("Error de conexión con la base de datos: " + e.getMessage());
        } catch (IOException e) {
            lblMensaje.setText("Error al cargar el menú principal: " + e.getMessage());
        }
    }

    private void abrirVentanaSegunRol(ActionEvent event, Usuario usuario) throws IOException {
        String rutaFxml;
        String tituloVentana;

        if ("Usuario".equalsIgnoreCase(usuario.getRol())) {
            rutaFxml = "/edu/utj/dsm/poo/sistema/ventas/Catalogo/CatalogoUsuario.fxml";
            tituloVentana = "Catálogo de Productos - Sistema de Ventas";
        } else {
            rutaFxml = "/com/mycompany/sistemaventas/MenuPrincipal.fxml";
            tituloVentana = "Sistema de Ventas";
        }

        Parent root = FXMLLoader.load(getClass().getResource(rutaFxml));
        Stage stagePrincipal = new Stage();
        stagePrincipal.setTitle(tituloVentana);
        stagePrincipal.setScene(new Scene(root));
        stagePrincipal.show();

        Stage stageLogin = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stageLogin.close();
    }

    @FXML
    void salirAplicacion(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }

}
