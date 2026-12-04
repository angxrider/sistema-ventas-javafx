// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.GestorImagenes;
import com.mycompany.sistemaventas.dao.ProveedorDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Proveedor;
import java.io.File;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;

public class ProveedorController implements Initializable {

    @FXML
    private TextField txtId, txtNombre, txtApellido, txtTelefono, txtRfc, txtEmpresa, txtRutaImagen;
    @FXML
    private Label lblErrorId, lblErrorNombre, lblErrorApellido, lblErrorTelefono, lblErrorRfc, lblErrorEmpresa;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private ImageView imgVistaPrevia;
    @FXML
    private TableView<Proveedor> tabla;
    @FXML
    private TableColumn<Proveedor, Integer> colId;
    @FXML
    private TableColumn<Proveedor, String> colEmpresa, colNombre, colRfc, colTelefono;

    private final ObservableList<Proveedor> lista = FXCollections.observableArrayList();
    private final ProveedorDAO dao = new ProveedorDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEmpresa.setCellValueFactory(new PropertyValueFactory<>("empresa"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colRfc.setCellValueFactory(new PropertyValueFactory<>("rfc"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tabla.setItems(lista);

        configurarFiltrosTeclado();
        configurarListenersTiempoReal();
        cargarTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtId.setDisable(true);
                txtNombre.setText(sel.getNombre());
                txtApellido.setText(sel.getApellido());
                txtTelefono.setText(sel.getTelefono());
                txtRfc.setText(sel.getRfc());
                txtEmpresa.setText(sel.getEmpresa());
                txtRutaImagen.setText(sel.getRutaImagen());
                cargarImagen(sel.getRutaImagen());
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(false);
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarTabla() {
        try {
            lista.setAll(dao.listar());
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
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
        txtRfc.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-Z0-9]")) {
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
        txtRfc.textProperty().addListener((obs, o, n) -> {
            validarRfc();
            actualizarEstadoGuardar();
        });
        txtEmpresa.textProperty().addListener((obs, o, n) -> {
            validarEmpresa();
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
            lblErrorNombre.setText("Solo letras");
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
            lblErrorApellido.setText("Solo letras");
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
            lblErrorTelefono.setText("Formato: 10 dígitos");
            return false;
        }
        lblErrorTelefono.setText("");
        return true;
    }

    private boolean validarRfc() {
        String val = txtRfc.getText().trim();
        if (val.isEmpty()) {
            lblErrorRfc.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[A-Za-z]{3,4}\\d{6}[A-Za-z0-9]{3}")) {
            lblErrorRfc.setText("Formato RFC (12-13 caracteres)");
            return false;
        }
        lblErrorRfc.setText("");
        return true;
    }

    private boolean validarEmpresa() {
        String val = txtEmpresa.getText().trim();
        if (val.isEmpty()) {
            lblErrorEmpresa.setText("Este campo es obligatorio");
            return false;
        }
        lblErrorEmpresa.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarId() & validarNombre() & validarApellido() & validarTelefono() & validarRfc() & validarEmpresa();
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText(), errNom = lblErrorNombre.getText(), errApe = lblErrorApellido.getText();
            String errTel = lblErrorTelefono.getText(), errRfc = lblErrorRfc.getText(), errEmp = lblErrorEmpresa.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorNombre.setText(errNom);
            lblErrorApellido.setText(errApe);
            lblErrorTelefono.setText(errTel);
            lblErrorRfc.setText(errRfc);
            lblErrorEmpresa.setText(errEmp);
            btnGuardar.setDisable(!valido);
        }
    }

    private void estadoInicialBotones() {
        modoCaptura = false;
        txtId.setDisable(false);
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
        txtId.setDisable(false);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtId.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos del formulario Proveedor son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaProyecto = GestorImagenes.copiarImagenProyecto(txtRutaImagen.getText().trim(), "proveedores");
            Proveedor p = new Proveedor(
                    Integer.parseInt(txtId.getText().trim()),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtRfc.getText().trim().toUpperCase()
            );
            p.setTelefono(txtTelefono.getText().trim());
            p.setEmpresa(txtEmpresa.getText().trim());
            p.setRutaImagen(rutaProyecto);

            if (dao.insertar(p)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Proveedor registrado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Proveedor sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaNueva = txtRutaImagen.getText().trim();
            String rutaAnterior = sel.getRutaImagen();
            String rutaFinal = GestorImagenes.copiarImagenProyecto(rutaNueva, "proveedores");

            if (rutaAnterior != null && !rutaAnterior.isEmpty() && !rutaAnterior.equals(rutaFinal)) {
                GestorImagenes.eliminarImagenFisica(rutaAnterior);
            }

            Proveedor p = new Proveedor(
                    Integer.parseInt(txtId.getText().trim()),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtRfc.getText().trim().toUpperCase()
            );
            p.setTelefono(txtTelefono.getText().trim());
            p.setEmpresa(txtEmpresa.getText().trim());
            p.setRutaImagen(rutaFinal);

            if (dao.actualizar(p)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Proveedor actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        Proveedor sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar al proveedor '" + sel.getEmpresa() + "'?")) {
            return;
        }
        try {
            String rutaImg = sel.getRutaImagen();
            if (dao.eliminar(sel.getId())) {
                GestorImagenes.eliminarImagenFisica(rutaImg);
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Proveedor e imagen eliminados correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Eliminar", ex.getMessage());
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
        txtApellido.clear();
        txtTelefono.clear();
        txtRfc.clear();
        txtEmpresa.clear();
        txtRutaImagen.clear();
        imgVistaPrevia.setImage(null);
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorNombre.setText("");
        lblErrorApellido.setText("");
        lblErrorTelefono.setText("");
        lblErrorRfc.setText("");
        lblErrorEmpresa.setText("");
    }

    private void cargarImagen(String ruta) {
        if (ruta != null && !ruta.isEmpty() && new File(ruta).exists()) {
            imgVistaPrevia.setImage(new Image(new File(ruta).toURI().toString()));
        } else {
            imgVistaPrevia.setImage(null);
        }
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
