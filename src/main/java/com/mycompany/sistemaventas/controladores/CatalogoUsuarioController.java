// Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.controladores;

import com.mycompany.sistemaventas.bd.SesionActual;
import com.mycompany.sistemaventas.dao.AuthDAO;
import com.mycompany.sistemaventas.dao.PermisoDAO;
import com.mycompany.sistemaventas.dao.ProductoDAO;
import edu.utj.dsm.poo.sistema.ventas.modelos.Producto;
import edu.utj.dsm.poo.sistema.ventas.modelos.Usuario;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CatalogoUsuarioController implements Initializable {

    private static final String TODAS_CATEGORIAS = "Todas las categorías";

    @FXML
    private Label lblUsuarioActivo;
    @FXML
    private Label lblTotalProductos;
    @FXML
    private ComboBox<String> cbCategoria;
    @FXML
    private TextField txtBuscar;
    @FXML
    private FlowPane contenedorProductos;

    private final AuthDAO authDAO = new AuthDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    private List<Producto> listaCompleta = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Usuario u = SesionActual.getUsuario();
        if (u != null) {
            lblUsuarioActivo.setText("Hola, " + u.getNombreCompleto());
        }

        if (permisoDAO.puedeAccederModulo("Productos")) {
            cargarProductos();
            configurarFiltros();
        }
    }

    private void cargarProductos() {
        try {
            listaCompleta = productoDAO.listar();
            cargarCategorias();
            renderizarTarjetas(listaCompleta);
        } catch (SQLException e) {
            lblTotalProductos.setText("Error al cargar productos");
            e.printStackTrace();
        }
    }

    private void cargarCategorias() {
        Set<String> categorias = new TreeSet<>();
        for (Producto p : listaCompleta) {
            if (p.getCategoria() != null && p.getCategoria().getNombre() != null) {
                categorias.add(p.getCategoria().getNombre());
            }
        }
        cbCategoria.getItems().clear();
        cbCategoria.getItems().add(TODAS_CATEGORIAS);
        cbCategoria.getItems().addAll(categorias);
        cbCategoria.setValue(TODAS_CATEGORIAS);
    }

    private void configurarFiltros() {
        cbCategoria.valueProperty().addListener((obs, anterior, nueva) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String catSeleccionada = cbCategoria.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : listaCompleta) {
            String nombre = p.getNombre() != null ? p.getNombre().toLowerCase() : "";
            String categoria = (p.getCategoria() != null && p.getCategoria().getNombre() != null)
                    ? p.getCategoria().getNombre() : "";

            boolean coincideCategoria = catSeleccionada == null
                    || TODAS_CATEGORIAS.equals(catSeleccionada)
                    || categoria.equalsIgnoreCase(catSeleccionada);

            boolean coincideNombre = texto.isEmpty() || nombre.contains(texto);

            if (coincideCategoria && coincideNombre) {
                filtrados.add(p);
            }
        }
        renderizarTarjetas(filtrados);
    }

    private void renderizarTarjetas(List<Producto> productos) {
        contenedorProductos.getChildren().clear();
        for (Producto p : productos) {
            contenedorProductos.getChildren().add(crearTarjetaProducto(p));
        }
        lblTotalProductos.setText("Mostrando " + productos.size() + " producto(s)");
    }

    private VBox crearTarjetaProducto(Producto p) {
        VBox tarjeta = new VBox(8.0);
        tarjeta.setPrefWidth(210.0);
        tarjeta.setAlignment(Pos.TOP_CENTER);
        tarjeta.setPadding(new Insets(12.0));
        tarjeta.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #e2e8f0;"
                + "-fx-border-radius: 10;"
        );

        ImageView imgView = crearVistaImagen(p.getRutaImagen());

        Label lblNombre = new Label(p.getNombre());
        lblNombre.setWrapText(true);
        lblNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        String nombreCat = (p.getCategoria() != null) ? p.getCategoria().getNombre() : "Sin categoría";
        Label lblCategoria = new Label(nombreCat);
        lblCategoria.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        Label lblPrecio = new Label(String.format("$%.2f", p.getPrecio()));
        lblPrecio.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #16a34a;");

        String textoStock = p.getStock() > 0 ? "Disponible: " + p.getStock() : "Agotado";
        String colorStock = p.getStock() > 0 ? "#475569" : "#dc2626";
        Label lblStock = new Label(textoStock);
        lblStock.setStyle("-fx-font-size: 12px; -fx-text-fill: " + colorStock + ";");

        tarjeta.getChildren().addAll(imgView, lblNombre, lblCategoria, lblPrecio, lblStock);
        return tarjeta;
    }

    private ImageView crearVistaImagen(String rutaImagen) {
        ImageView imgView = new ImageView();
        imgView.setFitWidth(170.0);
        imgView.setFitHeight(130.0);
        imgView.setPreserveRatio(true);

        if (rutaImagen != null && !rutaImagen.isBlank()) {
            File archivo = new File(rutaImagen);
            if (archivo.exists()) {
                imgView.setImage(new Image(archivo.toURI().toString()));
            }
        }
        return imgView;
    }

    @FXML
    void cerrarSesion(ActionEvent event) {
        try {
            authDAO.cerrarSesion();
            Parent root = FXMLLoader.load(getClass().getResource("/edu/utj/dsm/poo/sistema/ventas/Login/Login.fxml"));
            Stage stageLogin = new Stage();
            stageLogin.setTitle("Iniciar Sesión - Sistema de Ventas");
            stageLogin.setResizable(false);
            stageLogin.setScene(new Scene(root, 420, 440));
            stageLogin.show();

            Stage stageActual = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stageActual.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
