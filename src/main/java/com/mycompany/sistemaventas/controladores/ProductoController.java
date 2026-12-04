// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.GestorImagenes;
import com.mycompany.sistemaventas.dao.CategoriaDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import com.mycompany.sistemaventas.dao.ProductoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Categoria;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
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

public class ProductoController implements Initializable {

    @FXML
    private TextField txtId, txtCodigo, txtNombre, txtPrecio, txtStock, txtRutaImagen;
    @FXML
    private Label lblErrorId, lblErrorCodigo, lblErrorNombre, lblErrorPrecio, lblErrorStock;
    @FXML
    private ComboBox<Categoria> cmbCategoria;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private ImageView imgVistaPrevia;
    @FXML
    private TableView<Producto> tabla;
    @FXML
    private TableColumn<Producto, Integer> colId, colStock;
    @FXML
    private TableColumn<Producto, String> colCodigo, colNombre;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Categoria> colCategoria;

    private final ObservableList<Producto> lista = FXCollections.observableArrayList();
    private final ProductoDAO dao = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        tabla.setItems(lista);

        txtId.setDisable(true);
        txtId.setPromptText("Automático");

        configurarFiltrosTeclado();
        configurarListenersTiempoReal();
        cargarCombosYTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtCodigo.setText(sel.getCodigo());
                txtNombre.setText(sel.getNombre());
                txtPrecio.setText(String.valueOf(sel.getPrecio()));
                txtStock.setText(String.valueOf(sel.getStock()));
                cmbCategoria.setValue(sel.getCategoria());
                txtRutaImagen.setText(sel.getRutaImagen());
                cargarImagen(sel.getRutaImagen());
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(!permisoDAO.puedeEliminar());
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarCombosYTabla() {
        try {
            cmbCategoria.setItems(FXCollections.observableArrayList(categoriaDAO.listar()));
            if (!cmbCategoria.getItems().isEmpty()) {
                cmbCategoria.getSelectionModel().selectFirst();
            }
            lista.setAll(dao.listar());
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
    }

    private void configurarFiltrosTeclado() {
        txtStock.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtCodigo.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[a-zA-Z0-9-]")) {
                e.consume();
            }
        });
        txtPrecio.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9.]") || (e.getCharacter().equals(".") && txtPrecio.getText().contains("."))) {
                e.consume();
            }
        });
    }

    private void configurarListenersTiempoReal() {
        txtCodigo.textProperty().addListener((obs, o, n) -> {
            validarCodigo();
            actualizarEstadoGuardar();
        });
        txtNombre.textProperty().addListener((obs, o, n) -> {
            validarNombre();
            actualizarEstadoGuardar();
        });
        txtPrecio.textProperty().addListener((obs, o, n) -> {
            validarPrecio();
            actualizarEstadoGuardar();
        });
        txtStock.textProperty().addListener((obs, o, n) -> {
            validarStock();
            actualizarEstadoGuardar();
        });
    }

    private boolean validarCodigo() {
        String val = txtCodigo.getText().trim();
        if (val.isEmpty()) {
            lblErrorCodigo.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("[a-zA-Z0-9-]+")) {
            lblErrorCodigo.setText("Formato esperado: PROD-01");
            return false;
        }
        lblErrorCodigo.setText("");
        return true;
    }

    private boolean validarNombre() {
        String val = txtNombre.getText().trim();
        if (val.isEmpty()) {
            lblErrorNombre.setText("Este campo es obligatorio");
            return false;
        }
        lblErrorNombre.setText("");
        return true;
    }

    private boolean validarPrecio() {
        String val = txtPrecio.getText().trim();
        if (val.isEmpty()) {
            lblErrorPrecio.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d+(\\.\\d{1,2})?") || Double.parseDouble(val) <= 0) {
            lblErrorPrecio.setText("Decimal mayor a 0");
            return false;
        }
        lblErrorPrecio.setText("");
        return true;
    }

    private boolean validarStock() {
        String val = txtStock.getText().trim();
        if (val.isEmpty()) {
            lblErrorStock.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{1,9}") || Integer.parseInt(val) < 0) {
            lblErrorStock.setText("Entero >= 0");
            return false;
        }
        lblErrorStock.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarCodigo() & validarNombre() & validarPrecio() & validarStock() & (cmbCategoria.getValue() != null);
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errCod = lblErrorCodigo.getText(), errNom = lblErrorNombre.getText();
            String errPre = lblErrorPrecio.getText(), errStk = lblErrorStock.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorCodigo.setText(errCod);
            lblErrorNombre.setText(errNom);
            lblErrorPrecio.setText(errPre);
            lblErrorStock.setText(errStk);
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
        if (cmbCategoria.getItems().isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin Categorías", "Primero debes registrar al menos una Categoría en la base de datos.");
            return;
        }
        limpiarCampos();
        limpiarMensajesError();
        modoCaptura = true;
        txtId.setDisable(true);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtCodigo.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos del formulario Producto son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaProyecto = GestorImagenes.copiarImagenProyecto(txtRutaImagen.getText().trim(), "productos");
            Producto p = new Producto(
                    0,
                    txtCodigo.getText().trim().toUpperCase(),
                    txtNombre.getText().trim(),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            p.setStock(Integer.parseInt(txtStock.getText().trim()));
            p.setCategoria(cmbCategoria.getValue());
            p.setRutaImagen(rutaProyecto);

            if (dao.insertar(p)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Producto registrado correctamente con ID: " + p.getId());
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Producto sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            String rutaNueva = txtRutaImagen.getText().trim();
            String rutaAnterior = sel.getRutaImagen();
            String rutaFinal = GestorImagenes.copiarImagenProyecto(rutaNueva, "productos");

            if (rutaAnterior != null && !rutaAnterior.isEmpty() && !rutaAnterior.equals(rutaFinal)) {
                GestorImagenes.eliminarImagenFisica(rutaAnterior);
            }

            Producto p = new Producto(
                    sel.getId(),
                    txtCodigo.getText().trim().toUpperCase(),
                    txtNombre.getText().trim(),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            p.setStock(Integer.parseInt(txtStock.getText().trim()));
            p.setCategoria(cmbCategoria.getValue());
            p.setRutaImagen(rutaFinal);

            if (dao.actualizar(p)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Producto actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        if (!permisoDAO.puedeEliminar()) {
            alerta(Alert.AlertType.WARNING, "Acceso Denegado", "No tienes permisos para eliminar productos.");
            return;
        }
        Producto sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar el producto '" + sel.getNombre() + "'?")) {
            return;
        }
        try {
            String rutaImg = sel.getRutaImagen();
            if (dao.eliminar(sel.getId())) {
                GestorImagenes.eliminarImagenFisica(rutaImg);
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Producto e imagen eliminados correctamente.");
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
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        txtRutaImagen.clear();
        if (!cmbCategoria.getItems().isEmpty()) {
            cmbCategoria.getSelectionModel().selectFirst();
        }
        imgVistaPrevia.setImage(null);
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorCodigo.setText("");
        lblErrorNombre.setText("");
        lblErrorPrecio.setText("");
        lblErrorStock.setText("");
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
