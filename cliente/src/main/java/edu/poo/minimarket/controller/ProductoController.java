package edu.poo.minimarket.controller;

import edu.poo.minimarket.model.Producto;
import edu.poo.minimarket.repository.ProductoRepository;
import edu.poo.minimarket.view.ConsolaView;
import java.util.List;

/**
 * Gestiona el menú de productos: CRUD completo y filtro por categoría y estado.
 */
public class ProductoController extends CrudController<Producto> {

    private static final int FILTRAR = 6;

    private final ProductoRepository productoRepository;

    /**
     * @param productoRepository repositorio de productos
     * @param vista              vista de consola
     */
    public ProductoController(ProductoRepository productoRepository, ConsolaView vista) {
        super(productoRepository, vista, "producto");
        this.productoRepository = productoRepository;
    }

    @Override
    protected int leerOpcion() {
        return vista.leerOpcionMenuProductos();
    }

    @Override
    protected Producto leerDatos(Producto actual) {
        return vista.leerProducto(actual);
    }

    @Override
    protected List<String> validar(Producto datos) {
        return Validador.validar(datos);
    }

    @Override
    protected void mostrar(List<Producto> registros) {
        vista.mostrarProductos(registros);
    }

    @Override
    protected void ejecutarOpcionAdicional(int opcion) {
        if (opcion == FILTRAR) {
            filtrar();
        } else {
            super.ejecutarOpcionAdicional(opcion);
        }
    }

    private void filtrar() {
        String categoria = vista.leerCategoriaFiltro();
        Boolean activo = vista.leerEstadoFiltro();
        mostrar(productoRepository.filtrar(categoria, activo));
    }
}
