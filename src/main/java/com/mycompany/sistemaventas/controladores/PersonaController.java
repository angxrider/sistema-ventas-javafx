// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;
import edu.utj.dsm.poo.sistema.ventas.modelos.Persona;

public class PersonaController implements Initializable {

    @FXML
    private TextField txtId, txtNombre, txtApellido, txtTelefono, txtRutaImagen;
    @FXML
    private Label lblErrorId, lblErrorNombre, lblErrorApellido, lblErrorTelefono;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private ImageView imgVistaPrevia;
    @FXML
    private TableView<Persona> tabla;
    @FXML
    private TableColumn<Persona, Integer> colId;
    @FXML
    private TableColumn<Persona, String> colNombre, colApellido, colTelefono;

    private final ObservableList<Persona> lista = FXCollections.observableArrayList();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        Persona ejemplo = new Persona(1, "Carlos", "Mendoza") {
        };
        ejemplo.setTelefono("3312345678");
        lista.add(ejemplo);
        tabla.setItems(lista);

        configurarFiltrosTeclado();
        configurarListenersTiempoReal();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtNombre.setText(sel.getNombre());
                txtApellido.setText(sel.getApellido());
                txtTelefono.setText(sel.getTelefono());
                txtRutaImagen.setText(sel.getRutaImagen());
                cargarImagen(sel.getRutaImagen());
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(false);
                btnGuardar.setDisable(true);
            }
        });
    }

    private void configurarFiltrosTeclado() {
        txtId.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtTelefono.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtNombre.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]")) {
                e.consume();
            }
        });
        txtApellido.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]")) {
                e.consume();
            }
        });
    }

    private void configurarListenersTiempoReal() {
        txtId.textProperty().addListener((obs, o, n) -> {
            validarId();
            actualizarEstadoGuardar();
        });
        txtNombre.textProperty().addListener((obs, o, n) -> {
            validarNombre();
            actualizarEstadoGuardar();
        });
        txtApellido.textProperty().addListener((obs, o, n) -> {
            validarApellido();
            actualizarEstadoGuardar();
        });
        txtTelefono.textProperty().addListener((obs, o, n) -> {
            validarTelefono();
            actualizarEstadoGuardar();
        });
    }

    private boolean validarId() {
        String val = txtId.getText().trim();
        if (val.isEmpty()) {
            lblErrorId.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{1,9}") || Integer.parseInt(val) <= 0) {
            lblErrorId.setText("Entero entre 1 y 999,999,999");
            return false;
        }
        lblErrorId.setText("");
        return true;
    }

    private boolean validarNombre() {
        String val = txtNombre.getText().trim();
        if (val.isEmpty()) {
            lblErrorNombre.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            lblErrorNombre.setText("Solo se permiten letras");
            return false;
        }
        lblErrorNombre.setText("");
        return true;
    }

    private boolean validarApellido() {
        String val = txtApellido.getText().trim();
        if (val.isEmpty()) {
            lblErrorApellido.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            lblErrorApellido.setText("Solo se permiten letras");
            return false;
        }
        lblErrorApellido.setText("");
        return true;
    }

    private boolean validarTelefono() {
        String val = txtTelefono.getText().trim();
        if (val.isEmpty()) {
            lblErrorTelefono.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{10}")) {
            lblErrorTelefono.setText("Formato esperado: 10 dígitos numéricos");
            return false;
        }
        lblErrorTelefono.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarId() & validarNombre() & validarApellido() & validarTelefono();
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText();
            String errNom = lblErrorNombre.getText();
            String errApe = lblErrorApellido.getText();
            String errTel = lblErrorTelefono.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorNombre.setText(errNom);
            lblErrorApellido.setText(errApe);
            lblErrorTelefono.setText(errTel);
            btnGuardar.setDisable(!valido);
        }
    }

    private void estadoInicialBotones() {
        modoCaptura = false;
        btnNuevo.setDisable(false);
        btnValidar.setDisable(false);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnLimpiar.setDisable(false);
    }

    @FXML
    void seleccionarImagen(ActionEvent e) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(txtId.getScene().getWindow());
        if (f != null) {
            txtRutaImagen.setText(f.getAbsolutePath());
            cargarImagen(f.getAbsolutePath());
        }
    }

    @FXML
    void onNuevo(ActionEvent e) {
        limpiarCampos();
        limpiarMensajesError();
        modoCaptura = true;
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtId.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos del formulario Persona cumplen las validaciones.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Formulario Persona validado correctamente.");
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Edición Validada", "Datos de Persona validados para edición visual.");
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        alerta(Alert.AlertType.INFORMATION, "Acción Visual", "Eliminación simulada ejecutada sobre el registro seleccionado.");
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
        txtApellido.clear();
        txtTelefono.clear();
        txtRutaImagen.clear();
        imgVistaPrevia.setImage(null);
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorNombre.setText("");
        lblErrorApellido.setText("");
        lblErrorTelefono.setText("");
    }

    private void cargarImagen(String ruta) {
        if (ruta != null && !ruta.isEmpty() && new File(ruta).exists()) {
            imgVistaPrevia.setImage(new Image(new File(ruta).toURI().toString()));
        } else {
            imgVistaPrevia.setImage(null);
        }
    }

    private void alerta(Alert.AlertType t, String tit, String msg) {
        Alert a = new Alert(t);
        a.setTitle(tit);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
