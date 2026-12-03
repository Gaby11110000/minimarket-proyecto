package edu.poo.minimarket.repository;

import edu.poo.minimarket.model.Producto;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso al recurso /productos de la API.
 */
public class ProductoRepository extends ApiCrudRepository<Producto> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public ProductoRepository(ApiClient apiClient) {
        super(apiClient, "/productos", Producto.class);
    }

    /**
     * Consulta los productos aplicando los filtros opcionales de la API
     * (GET /productos?categoria=...&amp;activo=...).
     *
     * @param categoria categoría a filtrar, o null para no filtrar por categoría
     * @param activo    true para activos, false para inactivos, o null para todos
     * @return productos que cumplen los filtros
     */
    public List<Producto> filtrar(String categoria, Boolean activo) {
        List<String> filtros = new ArrayList<>();
        if (categoria != null) {
            filtros.add("categoria=" + URLEncoder.encode(categoria, StandardCharsets.UTF_8));
        }
        if (activo != null) {
            filtros.add("activo=" + activo);
        }
        return listarPaginado(String.join("&", filtros));
    }
}
