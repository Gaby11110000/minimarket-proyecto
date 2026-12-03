package edu.poo.minimarket.controller;

import edu.poo.minimarket.repository.ApiClient;
import edu.poo.minimarket.repository.ClienteRepository;
import edu.poo.minimarket.repository.ProductoRepository;
import edu.poo.minimarket.repository.VentaRepository;
import edu.poo.minimarket.view.ConsolaView;
import edu.poo.minimarket.view.EntradaFinalizadaException;

/**
 * Punto de entrada: crea los objetos y conecta sus dependencias.
 * La dirección de la API puede cambiarse con el primer argumento del programa.
 */
public class Main {

    private static final String URL_API_POR_DEFECTO = "http://127.0.0.1:8000";

    private Main() {
    }

    /**
     * Inicia el cliente de MiniMarketAPI.
     *
     * @param args opcional: dirección de la API, por ejemplo http://127.0.0.1:8000
     */
    public static void main(String[] args) {
        String urlApi = args.length > 0 ? args[0] : URL_API_POR_DEFECTO;
        ApiClient apiClient = new ApiClient(urlApi);
        ConsolaView vista = new ConsolaView();
        MinimarketController controlador = new MinimarketController(
                new ProductoController(new ProductoRepository(apiClient), vista),
                new ClienteController(new ClienteRepository(apiClient), vista),
                new VentaController(new VentaRepository(apiClient), vista),
                vista);
        try {
            controlador.iniciar();
        } catch (EntradaFinalizadaException e) {
            vista.mostrarMensaje("Entrada finalizada. Hasta pronto.");
        }
    }
}
