// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.DetalleCompraDAO;
import com.mycompany.sistemaventas.dao.ProductoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Compra;
import edu.utj.dsm.poo.sistema.ventas.modelos.DetalleCompra;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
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

public class DetalleCompraController implements Initializable {

    @FXML
    private TextField txtId, txtIdCompra, txtCantidad, txtPrecioCompra;
    @FXML
    private Label lblErrorId, lblErrorIdCompra, lblErrorCantidad, lblErrorPrecio;
    @FXML
    private ComboBox<Producto> cmbProducto;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private TableView<DetalleCompra> tabla;
    @FXML
    private TableColumn<DetalleCompra, Integer> colId, colCantidad;
    @FXML
    private TableColumn<DetalleCompra, Producto> colProducto;
    @FXML
    private TableColumn<DetalleCompra, Double> colPrecio, colSubtotal;

    private final ObservableList<DetalleCompra> lista = FXCollections.observableArrayList();
    private final DetalleCompraDAO dao = new DetalleCompraDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioCompra"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tabla.setItems(lista);

        txtId.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtIdCompra.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtCantidad.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtPrecioCompra.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9.]") || (e.getCharacter().equals(".") && txtPrecioCompra.getText().contains("."))) {
                e.consume();
            }
        });

        txtId.textProperty().addListener((obs, o, n) -> {
            validarId();
            actualizarEstadoGuardar();
        });
        txtIdCompra.textProperty().addListener((obs, o, n) -> {
            validarIdCompra();
            actualizarEstadoGuardar();
        });
        txtCantidad.textProperty().addListener((obs, o, n) -> {
            validarCantidad();
            actualizarEstadoGuardar();
        });
        txtPrecioCompra.textProperty().addListener((obs, o, n) -> {
            validarPrecio();
            actualizarEstadoGuardar();
        });

        cargarCombosYTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtId.setDisable(true);
                txtIdCompra.setText(sel.getCompra() != null ? String.valueOf(sel.getCompra().getId()) : "");
                cmbProducto.setValue(sel.getProducto());
                txtCantidad.setText(String.valueOf(sel.getCantidad()));
                txtPrecioCompra.setText(String.valueOf(sel.getPrecioCompra()));
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(false);
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarCombosYTabla() {
        try {
            cmbProducto.setItems(FXCollections.observableArrayList(productoDAO.listar()));
            if (!cmbProducto.getItems().isEmpty()) {
                cmbProducto.getSelectionModel().selectFirst();
            }
            lista.setAll(dao.listar());
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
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

    private boolean validarIdCompra() {
        String val = txtIdCompra.getText().trim();
        if (val.isEmpty()) {
            lblErrorIdCompra.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{1,9}") || Integer.parseInt(val) <= 0) {
            lblErrorIdCompra.setText("Entero entre 1 y 999,999,999");
            return false;
        }
        lblErrorIdCompra.setText("");
        return true;
    }

    private boolean validarCantidad() {
        String val = txtCantidad.getText().trim();
        if (val.isEmpty()) {
            lblErrorCantidad.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{1,9}") || Integer.parseInt(val) <= 0) {
            lblErrorCantidad.setText("Entero entre 1 y 999,999,999");
            return false;
        }
        lblErrorCantidad.setText("");
        return true;
    }

    private boolean validarPrecio() {
        String val = txtPrecioCompra.getText().trim();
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

    private boolean validarFormularioCompleto() {
        return validarId() & validarIdCompra() & validarCantidad() & validarPrecio() & (cmbProducto.getValue() != null);
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText(), errIdC = lblErrorIdCompra.getText();
            String errCant = lblErrorCantidad.getText(), errPre = lblErrorPrecio.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorIdCompra.setText(errIdC);
            lblErrorCantidad.setText(errCant);
            lblErrorPrecio.setText(errPre);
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
    void onNuevo(ActionEvent e) {
        if (cmbProducto.getItems().isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin Productos", "Primero registra un Producto y una Compra en la base de datos.");
            return;
        }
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
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos de DetalleCompra son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Compra c = new Compra();
            c.setId(Integer.parseInt(txtIdCompra.getText().trim()));
            DetalleCompra dc = new DetalleCompra(
                    Integer.parseInt(txtId.getText().trim()),
                    c,
                    cmbProducto.getValue(),
                    Integer.parseInt(txtCantidad.getText().trim()),
                    Double.parseDouble(txtPrecioCompra.getText().trim())
            );
            if (dao.insertar(dc)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Detalle de Compra registrado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", "Verifica que el ID de Compra exista en la tabla Compras:\n" + ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Compra c = new Compra();
            c.setId(Integer.parseInt(txtIdCompra.getText().trim()));
            DetalleCompra dc = new DetalleCompra(
                    Integer.parseInt(txtId.getText().trim()),
                    c,
                    cmbProducto.getValue(),
                    Integer.parseInt(txtCantidad.getText().trim()),
                    Double.parseDouble(txtPrecioCompra.getText().trim())
            );
            if (dao.actualizar(dc)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Detalle de Compra actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        DetalleCompra sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar el detalle #" + sel.getId() + "?")) {
            return;
        }
        try {
            if (dao.eliminar(sel.getId())) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Detalle de Compra eliminado correctamente.");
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
        txtIdCompra.clear();
        txtCantidad.clear();
        txtPrecioCompra.clear();
        if (!cmbProducto.getItems().isEmpty()) {
            cmbProducto.getSelectionModel().selectFirst();
        }
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorIdCompra.setText("");
        lblErrorCantidad.setText("");
        lblErrorPrecio.setText("");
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
