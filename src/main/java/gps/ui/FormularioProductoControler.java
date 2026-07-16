package gps.ui;

import gps.cliente.ProductoClient;
import gps.modelo.Producto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class FormularioProductoControler {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtCategoria;
    @FXML private Label lblError;

    private final ProductoClient productoClient = new ProductoClient();

    private Producto productoEditando; // null si es "nuevo"
    private Stage stage;
    private Runnable alGuardar;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setAlGuardar(Runnable alGuardar) {
        this.alGuardar = alGuardar;
    }

    public void cargarProducto(Producto producto) {
        this.productoEditando = producto;
        lblTitulo.setText("Editar Producto");
        txtNombre.setText(producto.getNombre());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        txtCategoria.setText(producto.getCategoria());
    }

    @FXML
    private void onGuardar() {
        String nombre = txtNombre.getText().trim();
        String categoria = txtCategoria.getText().trim();
        String precioTexto = txtPrecio.getText().trim();

        if (nombre.isEmpty() || categoria.isEmpty() || precioTexto.isEmpty()) {
            lblError.setText("Completá todos los campos.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioTexto);
        } catch (NumberFormatException e) {
            lblError.setText("El precio tiene que ser un número (ej: 19.99).");
            return;
        }

        try {
            if (productoEditando == null) {
                // CORREGIDO: Usamos el constructor sin ID para productos nuevos
                Producto nuevo = new Producto(nombre, precio, categoria);
                productoClient.guardar(nuevo);
            } else {
                productoEditando.setNombre(nombre);
                productoEditando.setPrecio(precio);
                productoEditando.setCategoria(categoria);

                // CORREGIDO: Convertimos Long a int para el cliente
                productoClient.actualizar(productoEditando.getId().intValue(), productoEditando);
            }

            if (alGuardar != null) {
                alGuardar.run();
            }
            stage.close();

        } catch (IOException | InterruptedException e) {
            lblError.setText("No se pudo guardar. ¿Está corriendo el backend?");
        }
    }

    @FXML
    private void onCancelar() {
        stage.close();
    }
}