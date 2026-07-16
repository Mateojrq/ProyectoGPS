package gps.cliente;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gps.modelo.Producto;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ProductoClient {

    private static final String BASE_URL = "http://localhost:8080/productos";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // CORREGIDO: Maneja el objeto _embedded de Spring Data REST
    public List<Producto> obtenerTodos() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Convertimos la respuesta a un JsonNode para navegar por el JSON
        JsonNode root = mapper.readTree(response.body());

        // Accedemos a _embedded -> productos
        JsonNode productosNode = root.path("_embedded").path("productos");

        // Convertimos ese nodo específico a una lista de objetos Producto
        return mapper.readerForListOf(Producto.class).readValue(productosNode);
    }

    // El resto de tus métodos (buscarPorId, guardar, etc.)
    // funcionan bien si el servidor devuelve el objeto directamente.

    public Producto buscarPorId(int id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), Producto.class);
    }

    public void guardar(Producto producto) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(producto);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public void actualizar(int id, Producto producto) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(producto);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public void eliminar(int id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}