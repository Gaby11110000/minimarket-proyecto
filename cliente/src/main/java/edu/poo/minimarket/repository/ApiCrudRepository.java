package edu.poo.minimarket.repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación reutilizable del CRUD sobre un recurso REST.
 * La API pagina sus listados (máximo 100 por página), por lo que {@link #listar()}
 * recorre todas las páginas para devolver el recurso completo.
 *
 * @param <T> tipo del modelo que administra el repositorio
 */
public abstract class ApiCrudRepository<T> implements CrudRepository<T> {

    private static final int TAMANO_PAGINA = 100;

    protected final ApiClient apiClient;
    protected final String recurso;
    protected final Class<T> tipo;

    /**
     * @param apiClient cliente HTTP compartido
     * @param recurso   ruta del recurso, por ejemplo /productos
     * @param tipo      clase del modelo
     */
    protected ApiCrudRepository(ApiClient apiClient, String recurso, Class<T> tipo) {
        this.apiClient = apiClient;
        this.recurso = recurso;
        this.tipo = tipo;
    }

    @Override
    public List<T> listar() {
        return listarPaginado("");
    }

    @Override
    public T buscarPorId(int id) {
        return apiClient.obtener(recurso + "/" + id, tipo);
    }

    @Override
    public T crear(T entidad) {
        return apiClient.crear(recurso, entidad, tipo);
    }

    @Override
    public T actualizar(int id, T entidad) {
        return apiClient.actualizar(recurso + "/" + id, entidad, tipo);
    }

    @Override
    public void eliminar(int id) {
        apiClient.eliminar(recurso + "/" + id);
    }

    /**
     * Pide todas las páginas del recurso y las junta en una sola lista.
     *
     * @param filtros parámetros de consulta ya codificados, por ejemplo "activo=true"; vacío si no hay
     * @return todos los registros que cumplen los filtros
     */
    protected List<T> listarPaginado(String filtros) {
        String prefijo = filtros.isEmpty() ? "" : filtros + "&";
        List<T> todos = new ArrayList<>();
        int desplazamiento = 0;
        List<T> pagina;
        do {
            pagina = apiClient.obtenerLista(
                    recurso + "?" + prefijo + "offset=" + desplazamiento + "&limit=" + TAMANO_PAGINA,
                    tipo);
            todos.addAll(pagina);
            desplazamiento += TAMANO_PAGINA;
        } while (pagina.size() == TAMANO_PAGINA);
        return todos;
    }
}
