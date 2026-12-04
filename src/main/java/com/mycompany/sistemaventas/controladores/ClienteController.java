// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.GestorImagenes;
import com.mycompany.sistemaventas.dao.ClienteDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Cliente;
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

public class ClienteController implements Initializable {

    @FXML
    private TextField txtId, txtNombre, txtApellido, txtTelefono, txtNumeroCliente, txtDireccion, txtRutaImagen;
    @FXML
    private Label lblErrorId, lblErrorNombre, lblErrorApellido, lblErrorTelefono, lblErrorNumero, lblErrorDireccion;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private ImageView imgVistaPrevia;
    @FXML
    private TableView<Cliente> tabla;
    @FXML
    private TableColumn<Cliente, Integer> colId;
    @FXML
    private TableColumn<Cliente, String> colNombre, colApellido, colNumero, colDireccion;

    private final ObservableList<Cliente> lista = FXCollections.observableArrayList();
    private final ClienteDAO dao = new ClienteDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroCliente"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tabla.setItems(lista);

        txtId.setDisable(true);
        txtId.setPromptText("Automático");

        configurarFiltrosTeclado();
        configurarListenersTiempoReal();
        cargarTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtNombre.setText(sel.getNombre());
                txtApellido.setText(sel.getApellido());
                txtTelefono.setText(sel.getTelefono());
                txtNumeroCliente.setText(sel.getNumeroCliente());
                txtDireccion.setText(sel.getDireccion());
                txtRutaImagen.setText(sel.getRutaImagen());
                cargarImagen(sel.getRutaImagen());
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
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
    }

    private void configurarFiltrosTeclado() {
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
        txtNumeroCliente.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-Z0-9-]")) {
                e.consume();
            }
        });
    }

    private void configurarListenersTiempoReal() {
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
        txtNumeroCliente.textProperty().addListener((obs, o, n) -> {
            validarNumero();
            actualizarEstadoGuardar();
        });
        txtDireccion.textProperty().addListener((obs, o, n) -> {
            validarDireccion();
            actualizarEstadoGuardar();
        });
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

    private boolean validarNumero() {
        String val = txtNumeroCliente.getText().trim();
        if (val.isEmpty()) {
            lblErrorNumero.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[A-Za-z]{3}-\\d{2,}")) {
            lblErrorNumero.setText("Formato esperado: CLI-01");
            return false;
        }
        lblErrorNumero.setText("");
        return true;
    }

    private boolean validarDireccion() {
        String val = txtDireccion.getText().trim();
        if (val.isEmpty()) {
            lblErrorDireccion.setText("Este campo es obligatorio");
            return false;
        }
        lblErrorDireccion.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarNombre() & validarApellido() & validarTelefono() & validarNumero() & validarDireccion();
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errNom = lblErrorNombre.getText(), errApe = lblErrorApellido.getText();
            String errTel = lblErrorTelefono.getText(), errNum = lblErrorNumero.getText(), errDir = lblErrorDireccion.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorNombre.setText(errNom);
            lblErrorApellido.setText(errApe);
            lblErrorTelefono.setText(errTel);
            lblErrorNumero.setText(errNum);
            lblErrorDireccion.setText(errDir);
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
        txtId.setDisable(true);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtNombre.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos del formulario Cliente son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaProyecto = GestorImagenes.copiarImagenProyecto(txtRutaImagen.getText().trim(), "clientes");
            Cliente c = new Cliente(
                    0,
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtNumeroCliente.getText().trim().toUpperCase()
            );
            c.setTelefono(txtTelefono.getText().trim());
            c.setDireccion(txtDireccion.getText().trim());
            c.setRutaImagen(rutaProyecto);

            if (dao.insertar(c)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Cliente registrado correctamente con ID: " + c.getId());
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Cliente sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaNueva = txtRutaImagen.getText().trim();
            String rutaAnterior = sel.getRutaImagen();
            String rutaFinal = GestorImagenes.copiarImagenProyecto(rutaNueva, "clientes");

            if (rutaAnterior != null && !rutaAnterior.isEmpty() && !rutaAnterior.equals(rutaFinal)) {
                GestorImagenes.eliminarImagenFisica(rutaAnterior);
            }

            Cliente c = new Cliente(
                    sel.getId(),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtNumeroCliente.getText().trim().toUpperCase()
            );
            c.setTelefono(txtTelefono.getText().trim());
            c.setDireccion(txtDireccion.getText().trim());
            c.setRutaImagen(rutaFinal);

            if (dao.actualizar(c)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Cliente actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        if (!permisoDAO.puedeEliminar()) {
            alerta(Alert.AlertType.WARNING, "Acceso Denegado", "No tienes permisos para eliminar clientes.");
            return;
        }
        Cliente sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar al cliente '" + sel.getNombre() + " " + sel.getApellido() + "'?")) {
            return;
        }
        try {
            String rutaImg = sel.getRutaImagen();
            if (dao.eliminar(sel.getId())) {
                GestorImagenes.eliminarImagenFisica(rutaImg);
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Cliente e imagen eliminados correctamente.");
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
        txtNumeroCliente.clear();
        txtDireccion.clear();
        txtRutaImagen.clear();
        imgVistaPrevia.setImage(null);
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorNombre.setText("");
        lblErrorApellido.setText("");
        lblErrorTelefono.setText("");
        lblErrorNumero.setText("");
        lblErrorDireccion.setText("");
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
