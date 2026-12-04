// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.GestorImagenes;
import com.mycompany.sistemaventas.dao.EmpleadoDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Empleado;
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

public class EmpleadoController implements Initializable {

    @FXML
    private TextField txtId, txtNombre, txtApellido, txtTelefono, txtPuesto, txtSalario, txtRutaImagen;
    @FXML
    private Label lblErrorId, lblErrorNombre, lblErrorApellido, lblErrorTelefono, lblErrorPuesto, lblErrorSalario;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private ImageView imgVistaPrevia;
    @FXML
    private TableView<Empleado> tabla;
    @FXML
    private TableColumn<Empleado, Integer> colId;
    @FXML
    private TableColumn<Empleado, String> colNombre, colApellido, colPuesto;
    @FXML
    private TableColumn<Empleado, Double> colSalario;

    private final ObservableList<Empleado> lista = FXCollections.observableArrayList();
    private final EmpleadoDAO dao = new EmpleadoDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));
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
                txtPuesto.setText(sel.getPuesto());
                txtSalario.setText(String.valueOf(sel.getSalario()));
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
        txtPuesto.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]")) {
                e.consume();
            }
        });
        txtSalario.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9.]") || (e.getCharacter().equals(".") && txtSalario.getText().contains("."))) {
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
        txtPuesto.textProperty().addListener((obs, o, n) -> {
            validarPuesto();
            actualizarEstadoGuardar();
        });
        txtSalario.textProperty().addListener((obs, o, n) -> {
            validarSalario();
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

    private boolean validarPuesto() {
        String val = txtPuesto.getText().trim();
        if (val.isEmpty()) {
            lblErrorPuesto.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            lblErrorPuesto.setText("Solo letras");
            return false;
        }
        lblErrorPuesto.setText("");
        return true;
    }

    private boolean validarSalario() {
        String val = txtSalario.getText().trim();
        if (val.isEmpty()) {
            lblErrorSalario.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d+(\\.\\d{1,2})?") || Double.parseDouble(val) <= 0) {
            lblErrorSalario.setText("Decimal mayor a 0");
            return false;
        }
        lblErrorSalario.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarId() & validarNombre() & validarApellido() & validarTelefono() & validarPuesto() & validarSalario();
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText(), errNom = lblErrorNombre.getText(), errApe = lblErrorApellido.getText();
            String errTel = lblErrorTelefono.getText(), errPue = lblErrorPuesto.getText(), errSal = lblErrorSalario.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorNombre.setText(errNom);
            lblErrorApellido.setText(errApe);
            lblErrorTelefono.setText(errTel);
            lblErrorPuesto.setText(errPue);
            lblErrorSalario.setText(errSal);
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
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos del formulario Empleado son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaProyecto = GestorImagenes.copiarImagenProyecto(txtRutaImagen.getText().trim(), "empleados");
            Empleado emp = new Empleado(
                    Integer.parseInt(txtId.getText().trim()),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtPuesto.getText().trim()
            );
            emp.setTelefono(txtTelefono.getText().trim());
            emp.setSalario(Double.parseDouble(txtSalario.getText().trim()));
            emp.setRutaImagen(rutaProyecto);

            if (dao.insertar(emp)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Empleado registrado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Empleado sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaNueva = txtRutaImagen.getText().trim();
            String rutaAnterior = sel.getRutaImagen();
            String rutaFinal = GestorImagenes.copiarImagenProyecto(rutaNueva, "empleados");

            if (rutaAnterior != null && !rutaAnterior.isEmpty() && !rutaAnterior.equals(rutaFinal)) {
                GestorImagenes.eliminarImagenFisica(rutaAnterior);
            }

            Empleado emp = new Empleado(
                    Integer.parseInt(txtId.getText().trim()),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtPuesto.getText().trim()
            );
            emp.setTelefono(txtTelefono.getText().trim());
            emp.setSalario(Double.parseDouble(txtSalario.getText().trim()));
            emp.setRutaImagen(rutaFinal);

            if (dao.actualizar(emp)) {
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Empleado actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        if (!permisoDAO.puedeEliminar()) {
            alerta(Alert.AlertType.WARNING, "Acceso Denegado", "No tienes permisos para eliminar empleados.");
            return;
        }
        Empleado sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar al empleado '" + sel.getNombre() + " " + sel.getApellido() + "'?")) {
            return;
        }
        try {
            String rutaImg = sel.getRutaImagen();
            if (dao.eliminar(sel.getId())) {
                GestorImagenes.eliminarImagenFisica(rutaImg);
                cargarTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Empleado e imagen eliminados correctamente.");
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
        txtPuesto.clear();
        txtSalario.clear();
        txtRutaImagen.clear();
        imgVistaPrevia.setImage(null);
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorNombre.setText("");
        lblErrorApellido.setText("");
        lblErrorTelefono.setText("");
        lblErrorPuesto.setText("");
        lblErrorSalario.setText("");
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
