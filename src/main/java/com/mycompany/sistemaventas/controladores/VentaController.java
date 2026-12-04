// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.dao.ClienteDAO;
import com.mycompany.sistemaventas.dao.EmpleadoDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import com.mycompany.sistemaventas.dao.VentaDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Cliente;
import edu.utj.dsm.poo.sistema.ventas.modelos.Empleado;
import edu.utj.dsm.poo.sistema.ventas.modelos.Venta;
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

public class VentaController implements Initializable {

    @FXML
    private TextField txtId, txtTotal;
    @FXML
    private Label lblErrorId, lblErrorTotal;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private ComboBox<Empleado> cmbEmpleado;
    @FXML
    private Button btnNuevo, btnValidar, btnGuardar, btnEditar, btnEliminar, btnLimpiar;
    @FXML
    private TableView<Venta> tabla;
    @FXML
    private TableColumn<Venta, Integer> colId;
    @FXML
    private TableColumn<Venta, Cliente> colCliente;
    @FXML
    private TableColumn<Venta, Empleado> colEmpleado;
    @FXML
    private TableColumn<Venta, Double> colTotal;
    @FXML
    private TableColumn<Venta, Date> colFecha;

    private final ObservableList<Venta> lista = FXCollections.observableArrayList();
    private final VentaDAO dao = new VentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private boolean modoCaptura = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colEmpleado.setCellValueFactory(new PropertyValueFactory<>("empleado"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        tabla.setItems(lista);

        txtId.setDisable(true);
        txtId.setPromptText("Automático");

        txtTotal.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!e.getCharacter().matches("[0-9.]") || (e.getCharacter().equals(".") && txtTotal.getText().contains("."))) {
                e.consume();
            }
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
                cmbCliente.setValue(sel.getCliente());
                cmbEmpleado.setValue(sel.getEmpleado());
                txtTotal.setText(String.valueOf(sel.getTotal()));
                limpiarMensajesError();
                btnEditar.setDisable(false);
                btnEliminar.setDisable(!permisoDAO.puedeEliminar());
                btnGuardar.setDisable(true);
            }
        });
    }

    private void cargarCombosYTabla() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.listar()));
            cmbEmpleado.setItems(FXCollections.observableArrayList(empleadoDAO.listar()));
            if (!cmbCliente.getItems().isEmpty()) {
                cmbCliente.getSelectionModel().selectFirst();
            }
            if (!cmbEmpleado.getItems().isEmpty()) {
                cmbEmpleado.getSelectionModel().selectFirst();
            }
            lista.setAll(dao.listar());
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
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
        return validarTotal() & (cmbCliente.getValue() != null) & (cmbEmpleado.getValue() != null);
    }

    private void actualizarEstadoGuardar() {
        if (modoCaptura) {
            String errTot = lblErrorTotal.getText();
            boolean valido = validarFormularioCompleto();
            lblErrorTotal.setText(errTot);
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
        if (cmbCliente.getItems().isEmpty() || cmbEmpleado.getItems().isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Faltan Registros", "Debes registrar al menos un Cliente y un Empleado antes de crear una Venta.");
            return;
        }
        limpiarCampos();
        limpiarMensajesError();
        modoCaptura = true;
        txtId.setDisable(true);
        btnGuardar.setDisable(true);
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        txtTotal.requestFocus();
    }

    @FXML
    void onValidar(ActionEvent e) {
        if (validarFormularioCompleto()) {
            alerta(Alert.AlertType.INFORMATION, "Validación Exitosa", "Todos los datos de Venta son válidos.");
        }
    }

    @FXML
    void onGuardar(ActionEvent e) {
        if (!validarFormularioCompleto()) {
            return;
        }
        try {
            Venta v = new Venta(0, cmbCliente.getValue(), cmbEmpleado.getValue());
            v.setTotal(Double.parseDouble(txtTotal.getText().trim()));
            if (dao.insertar(v)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Guardado", "Venta registrada correctamente con ID: " + v.getId());
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Guardar", ex.getMessage());
        }
    }

    @FXML
    void onEditar(ActionEvent e) {
        Venta sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null || !validarFormularioCompleto()) {
            return;
        }
        try {
            Venta v = new Venta(sel.getId(), cmbCliente.getValue(), cmbEmpleado.getValue());
            v.setTotal(Double.parseDouble(txtTotal.getText().trim()));
            if (dao.actualizar(v)) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Actualizado", "Venta actualizada correctamente.");
            }
        } catch (SQLException ex) {
            alerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    @FXML
    void onEliminar(ActionEvent e) {
        if (!permisoDAO.puedeEliminar()) {
            alerta(Alert.AlertType.WARNING, "Acceso Denegado", "No tienes permisos para eliminar ventas.");
            return;
        }
        Venta sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        if (!confirmar("¿Eliminar la Venta #" + sel.getId() + "?")) {
            return;
        }
        try {
            if (dao.eliminar(sel.getId())) {
                cargarCombosYTabla();
                onLimpiar(null);
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Venta eliminada correctamente.");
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
        if (!cmbCliente.getItems().isEmpty()) {
            cmbCliente.getSelectionModel().selectFirst();
        }
        if (!cmbEmpleado.getItems().isEmpty()) {
            cmbEmpleado.getSelectionModel().selectFirst();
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
