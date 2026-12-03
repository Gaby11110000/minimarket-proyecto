package edu.poo.minimarket.repository;

import edu.poo.minimarket.model.Cliente;
import edu.poo.minimarket.model.Venta;
import java.util.List;

/**
 * Acceso al recurso /clientes de la API.
 */
public class ClienteRepository extends ApiCrudRepository<Cliente> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public ClienteRepository(ApiClient apiClient) {
        super(apiClient, "/clientes", Cliente.class);
    }

    /**
     * Consulta el historial de compras de un cliente (GET /clientes/{id}/ventas).
     *
     * @param clienteId identificador del cliente
     * @return ventas realizadas por el cliente
     * @throws ApiException si el cliente no existe o la API falla
     */
    public List<Venta> listarVentas(int clienteId) {
        return apiClient.obtenerLista(recurso + "/" + clienteId + "/ventas", Venta.class);
    }
}
