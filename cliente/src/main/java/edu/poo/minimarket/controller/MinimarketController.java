package edu.poo.minimarket.controller;

import edu.poo.minimarket.view.ConsolaView;

/**
 * Controlador del menú principal: deriva cada opción al controlador del recurso correspondiente.
 */
public class MinimarketController extends ControladorMenu {

    private static final int PRODUCTOS = 1;
    private static final int CLIENTES = 2;
    private static final int VENTAS = 3;

    private final ProductoController productoController;
    private final ClienteController clienteController;
    private final VentaController ventaController;

    /**
     * @param productoController controlador del menú de productos
     * @param clienteController  controlador del menú de clientes
     * @param ventaController    controlador del menú de ventas
     * @param vista              vista de consola
     */
    public MinimarketController(ProductoController productoController,
                                ClienteController clienteController,
                                VentaController ventaController,
                                ConsolaView vista) {
        super(vista);
        this.productoController = productoController;
        this.clienteController = clienteController;
        this.ventaController = ventaController;
    }

    @Override
    public void iniciar() {
        super.iniciar();
        vista.mostrarMensaje("Hasta pronto.");
    }

    @Override
    protected int leerOpcion() {
        return vista.leerOpcionMenuPrincipal();
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case PRODUCTOS -> productoController.iniciar();
            case CLIENTES -> clienteController.iniciar();
            case VENTAS -> ventaController.iniciar();
            default -> vista.mostrarError("Opción no válida.");
        }
    }
}
