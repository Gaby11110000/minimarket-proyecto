package edu.poo.minimarket.controller;

import edu.poo.minimarket.model.Venta;
import edu.poo.minimarket.repository.VentaRepository;
import edu.poo.minimarket.view.ConsolaView;
import java.util.List;

/**
 * Gestiona el menú de ventas: CRUD completo.
 */
public class VentaController extends CrudController<Venta> {

    /**
     * @param ventaRepository repositorio de ventas
     * @param vista           vista de consola
     */
    public VentaController(VentaRepository ventaRepository, ConsolaView vista) {
        super(ventaRepository, vista, "venta");
    }

    @Override
    protected int leerOpcion() {
        return vista.leerOpcionMenuVentas();
    }

    @Override
    protected Venta leerDatos(Venta actual) {
        return vista.leerVenta(actual);
    }

    @Override
    protected List<String> validar(Venta datos) {
        return Validador.validar(datos);
    }

    @Override
    protected void mostrar(List<Venta> registros) {
        vista.mostrarVentas(registros);
    }
}
