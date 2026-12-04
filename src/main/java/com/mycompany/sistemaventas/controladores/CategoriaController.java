// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.CategoriaDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Categoria;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

public class CategoriaController implements Initializable {

    @FXML
    private TextField txtId, txtNombre, txtDescripcion;
    @FXML
    private Label lblErrorId, lblErrorNombre, lblErrorDescripcion;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private TableView<Categoria> tabla;
    @FXML
    private TableColumn<Categoria, Integer> colId;
    @FXML
    private TableColumn<Categoria, String> colNombre, colDescripcion;

    private final ObservableList<Categoria> lista = FXCollections.observableArrayList();
    private final CategoriaDAO dao = new CategoriaDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        tabla.setItems(lista);

        txtId.setDisable(true);
        txtId.setPromptText("Automático");

        txtNombre.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]")) {
                e.consume();
            }
        });

        txtNombre.textProperty().addListener((obs, o, n) -> {
            validarNombre();
            actualizarEstadoGuardar();
        });
        txtDescripcion.textProperty().addListener((obs, o, n) -> {
            validarDescripcion();
            actualizarEstadoGuardar();
        });

        cargarTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtNombre.setText(sel.getNombre());
                txtDescripcion.setText(sel.getDescripcion());
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(!permisoDAO.puedeEliminar());
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarTabla() {
        try {
            lista.setAll(dao.listar());
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar las categorías:\n" + ex.getMessage());
        }
    }

    private boolean validarNombre() {
        String val = txtNombre.getText().trim();
        if (val.isEmpty()) {
            lblErrorNombre.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            lblErrorNombre.setText("Solo letras");
            return false;
        }
        lblErrorNombre.setText("");
        return true;
    }

    private boolean validarDescripcion() {
        String val = txtDescripcion.getText().trim();
        if (val.isEmpty()) {
            lblErrorDescripcion.setText("Este campo es obligatorio");
            return false;
        }
        lblErrorDescripcion.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarNombre() & validarDescripcion();
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errNom = lblErrorNombre.getText(), errDesc = lblErrorDescripcion.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorNombre.setText(errNom);
            lblErrorDescripcion.setText(errDesc);
            btnGuardar.setDisable(!valido);
        }
    }

    private void estadoInicialBotones() {
        modoCaptura = false;
        txtId.setDisable(true);
        btnNuevo.setDisable(false);
        btnValidar.setDisable(false);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnLimpiar.setDisable(false);
    }

    @FXML
    void onNuevo(ActionEvent e) {
        limpiarCampos();
        limpiarMensajesError();
        modoCaptura = true;
        txtId.setDisable(true);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtNombre.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos de Categoría son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Categoria c = new Categoria(0, txtNombre.getText().trim());
            c.setDescripcion(txtDescripcion.getText().trim());
            if (dao.insertar(c)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Categoría registrada correctamente con ID: " + c.getId());
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Categoria sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            Categoria c = new Categoria(sel.getId(), txtNombre.getText().trim());
            c.setDescripcion(txtDescripcion.getText().trim());
            if (dao.actualizar(c)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Categoría actualizada correctamente en la base de datos.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        if (!permisoDAO.puedeEliminar()) {
            alerta(Alert.AlertType.WARNING, "Acceso Denegado", "No tienes permisos para eliminar categorías.");
            return;
        }
        Categoria sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar la categoría '" + sel.getNombre() + "' de la base de datos?")) {
            return;
        }
        try {
            if (dao.eliminar(sel.getId())) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Categoría eliminada correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Eliminar", "No se puede eliminar (puede tener productos asociados):\n" + ex.getMessage());
        }
    }

    @FXML
    void onLimpiar(ActionEvent e) {
        limpiarCampos();
        limpiarMensajesError();
        estadoInicialBotones();
    }

    private void limpiarCampos() {
        txtId.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorNombre.setText("");
        lblErrorDescripcion.setText("");
    }

    private boolean confirmar(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    private void alerta(Alert.AlertType t, String tit, String msg) {
        Alert a = new Alert(t);
        a.setTitle(tit);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
