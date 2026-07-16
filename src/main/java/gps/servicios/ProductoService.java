package gps.servicios;

import gps.modelo.Producto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;

@Service
public class ProductoService {

    private final String URL = "http://localhost:8080/productos";
    private final RestTemplate restTemplate = new RestTemplate();

    // 1. LEER TODOS (Read)
    public List<Producto> obtenerTodos() {
        Producto[] productos = restTemplate.getForObject(URL, Producto[].class);
        return productos != null ? Arrays.asList(productos) : Collections.emptyList();
    }

    // 2. BUSCAR POR ID (Read)
    public Producto buscarPorId(int id) {
        return restTemplate.getForObject(URL + "/" + id, Producto.class);
    }

    // 3. CREAR (Create)
    public void guardar(Producto producto) {
        restTemplate.postForObject(URL, producto, Producto.class);
    }

    // 4. ACTUALIZAR (Update)
    public void actualizar(int id, Producto producto) {
        restTemplate.put(URL + "/" + id, producto);
    }

    // 5. ELIMINAR (Delete)
    public void eliminar(int id) {
        restTemplate.delete(URL + "/" + id);
    }
}