package gps.ui;

import gps.cliente.ProductoClient;
import gps.modelo.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

public class ListaProductosController {

    @FXML private TableView<Producto> tablaProductos;
    // CORREGIDO: Cambiado de Integer a Long para coincidir con el modelo
    @FXML private TableColumn<Producto, Long> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnRefrescar;
    @FXML private Label lblEstado;

    private final ProductoClient productoClient = new ProductoClient();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        cargarProductos();
    }

    private void cargarProductos() {
        try {
            var productos = productoClient.obtenerTodos();
            ObservableList<Producto> lista = FXCollections.observableArrayList(productos);
            tablaProductos.setItems(lista);
            lblEstado.setText("Productos cargados: " + lista.size());
        } catch (IOException | InterruptedException e) {
            lblEstado.setText("Error al conectar con el backend.");
            mostrarError("No se pudo conectar con el servidor.\nDetalle: " + e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        cargarProductos();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccioná un producto de la tabla primero.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(Producto producto) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/gps/view/FormularioProducto.fxml")
            );
            Parent root = loader.load();

            FormularioProductoControler controller = loader.getController();
            Stage stage = new Stage();
            controller.setStage(stage);
            controller.setAlGuardar(this::cargarProductos);

            if (producto != null) {
                controller.cargarProducto(producto);
            }

            stage.setScene(new Scene(root));
            stage.setTitle(producto == null ? "Nuevo Producto" : "Editar Producto");
            stage.show();

        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario.");
        }
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccioná un producto de la tabla primero.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionado.getNombre() + "\"?");
        confirmacion.setHeaderText(null);
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta.getText().equalsIgnoreCase("OK")) {
                try {
                    // CORREGIDO: Convertimos Long a int para el cliente
                    productoClient.eliminar(seleccionado.getId().intValue());
                    cargarProductos();
                } catch (IOException | InterruptedException e) {
                    mostrarError("No se pudo eliminar.\nDetalle: " + e.getMessage());
                }
            }
        });
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}