// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.CompraDAO;
import com.mycompany.sistemaventas.dao.ProveedorDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Compra;
import edu.utj.dsm.poo.sistema.ventas.modelos.Proveedor;
import java.net.URL;
import java.sql.SQLException;
import java.util.Date;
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

public class CompraController implements Initializable {

    @FXML
    private TextField txtId, txtTotal;
    @FXML
    private Label lblErrorId, lblErrorTotal;
    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private TableView<Compra> tabla;
    @FXML
    private TableColumn<Compra, Integer> colId;
    @FXML
    private TableColumn<Compra, Proveedor> colProveedor;
    @FXML
    private TableColumn<Compra, Double> colTotal;
    @FXML
    private TableColumn<Compra, Date> colFecha;

    private final ObservableList<Compra> lista = FXCollections.observableArrayList();
    private final CompraDAO dao = new CompraDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProveedor.setCellValueFactory(new PropertyValueFactory<>("proveedor"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        tabla.setItems(lista);

        txtId.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9]")) {
                e.consume();
            }
        });
        txtTotal.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9.]") || (e.getCharacter().equals(".") && txtTotal.getText().contains("."))) {
                e.consume();
            }
        });

        txtId.textProperty().addListener((obs, o, n) -> {
            validarId();
            actualizarEstadoGuardar();
        });
        txtTotal.textProperty().addListener((obs, o, n) -> {
            validarTotal();
            actualizarEstadoGuardar();
        });

        cargarCombosYTabla();
        estadoInicialBotones();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) {
                modoCaptura = false;
                txtId.setText(String.valueOf(sel.getId()));
                txtId.setDisable(true);
                cmbProveedor.setValue(sel.getProveedor());
                txtTotal.setText(String.valueOf(sel.getTotal()));
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(false);
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarCombosYTabla() {
        try {
            cmbProveedor.setItems(FXCollections.observableArrayList(proveedorDAO.listar()));
            if (!cmbProveedor.getItems().isEmpty()) {
                cmbProveedor.getSelectionModel().selectFirst();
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

    private boolean validarTotal() {
        String val = txtTotal.getText().trim();
        if (val.isEmpty()) {
            lblErrorTotal.setText("Este campo es obligatorio");
            return false;
        }
        if (!val.matches("\\d+(\\.\\d{1,2})?") || Double.parseDouble(val) <= 0) {
            lblErrorTotal.setText("Decimal mayor a 0");
            return false;
        }
        lblErrorTotal.setText("");
        return true;
    }

    private boolean validarFormularioCompleto() {
        return validarId() & validarTotal() & (cmbProveedor.getValue() != null);
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errId = lblErrorId.getText(), errTot = lblErrorTotal.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorId.setText(errId);
            lblErrorTotal.setText(errTot);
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
        if (cmbProveedor.getItems().isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin Proveedores", "Primero debes registrar al menos un Proveedor en la base de datos.");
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
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos de Compra son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Compra c = new Compra(Integer.parseInt(txtId.getText().trim()), cmbProveedor.getValue());
            c.setTotal(Double.parseDouble(txtTotal.getText().trim()));
            if (dao.insertar(c)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Compra registrada correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Compra c = new Compra(Integer.parseInt(txtId.getText().trim()), cmbProveedor.getValue());
            c.setTotal(Double.parseDouble(txtTotal.getText().trim()));
            if (dao.actualizar(c)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Compra actualizada correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        Compra sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar la Compra #" + sel.getId() + "?")) {
            return;
        }
        try {
            if (dao.eliminar(sel.getId())) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Compra eliminada correctamente.");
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
        txtTotal.clear();
        if (!cmbProveedor.getItems().isEmpty()) {
            cmbProveedor.getSelectionModel().selectFirst();
        }
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarMensajesError() {
        lblErrorId.setText("");
        lblErrorTotal.setText("");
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
