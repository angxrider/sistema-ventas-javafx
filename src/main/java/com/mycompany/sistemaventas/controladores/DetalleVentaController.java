// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.DetalleVentaDAO;
import com.mycompany.sistemaventas.dao.ProductoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.DetalleVenta;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
import edu.utj.dsm.poo.sistema.ventas.modelos.Venta;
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

public class DetalleVentaController implements Initializable {

    @FXML
    private TextField txtId, txtIdVenta, txtCantidad;
    @FXML
    private Label lblErrorId, lblErrorIdVenta, lblErrorCantidad;
    @FXML
    private ComboBox<Producto> cmbProducto;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private TableView<DetalleVenta> tabla;
    @FXML
    private TableColumn<DetalleVenta, Integer> colId, colCantidad;
    @FXML
    private TableColumn<DetalleVenta, Producto> colProducto;
    @FXML
    private TableColumn<DetalleVenta, Double> colPrecio, colSubtotal;

    private final ObservableList<DetalleVenta> lista = FXCollections.observableArrayList();
    private final DetalleVentaDAO dao = new DetalleVentaDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tabla.setItems(lista);

        txtId.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtIdVenta.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtCantidad.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });

        txtId.textProperty().addListener((obs, o, n) -> {
            validarId();
            actualizarEstadoGuardar();
        });
        txtIdVenta.textProperty().addListener((obs, o, n) -> {
            validarIdVenta();
            actualizarEstadoGuardar();
        });
        txtCantidad.textProperty().addListener((obs, o, n) -> {
            validarCantidad();
            actualizarEstadoGuardar();
        });

        cargarCombosYTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtId.setDisable(true);
                txtIdVenta.setText(sel.getVenta() != null ? String.valueOf(sel.getVenta().getId()) : "");
                cmbProducto.setValue(sel.getProducto());
                txtCantidad.setText(String.valueOf(sel.getCantidad()));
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

    private boolean validarIdVenta() {
        String val = txtIdVenta.getText().trim();
        if (val.isEmpty()) {
            lblErrorIdVenta.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d{1,9}") || Integer.parseInt(val) <= 0) {
            lblErrorIdVenta.setText("Entero entre 1 y 999,999,999");
            return false;
        }
        lblErrorIdVenta.setText("");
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

    private boolean validarFormularioCompleto() {
        return validarId() & validarIdVenta() & validarCantidad() & (cmbProducto.getValue() != null);
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText(), errIdV = lblErrorIdVenta.getText(), errCant = lblErrorCantidad.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorIdVenta.setText(errIdV);
            lblErrorCantidad.setText(errCant);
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
            alerta(Alert.AlertType.WARNING, "Sin Productos", "Primero registra un Producto y una Venta en la base de datos.");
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
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos de DetalleVenta son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Venta v = new Venta();
            v.setId(Integer.parseInt(txtIdVenta.getText().trim()));
            DetalleVenta dv = new DetalleVenta(Integer.parseInt(txtId.getText().trim()), v, cmbProducto.getValue(), Integer.parseInt(txtCantidad.getText().trim()));
            if (dao.insertar(dv)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Detalle de Venta registrado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", "Verifica que el ID de Venta exista en la tabla Ventas:\n" + ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Venta v = new Venta();
            v.setId(Integer.parseInt(txtIdVenta.getText().trim()));
            DetalleVenta dv = new DetalleVenta(Integer.parseInt(txtId.getText().trim()), v, cmbProducto.getValue(), Integer.parseInt(txtCantidad.getText().trim()));
            if (dao.actualizar(dv)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Detalle de Venta actualizado correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        DetalleVenta sel = tabla.getSelectionModel().getSelectedItem();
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
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Detalle de Venta eliminado correctamente.");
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
        txtIdVenta.clear();
        txtCantidad.clear();
        if (!cmbProducto.getItems().isEmpty()) {
            cmbProducto.getSelectionModel().selectFirst();
        }
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorIdVenta.setText("");
        lblErrorCantidad.setText("");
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
