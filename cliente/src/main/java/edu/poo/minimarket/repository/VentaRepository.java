package edu.poo.minimarket.repository;

import edu.poo.minimarket.model.Venta;

/**
 * Acceso al recurso /ventas de la API.
 */
public class VentaRepository extends ApiCrudRepository<Venta> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public VentaRepository(ApiClient apiClient) {
        super(apiClient, "/ventas", Venta.class);
    }
}
