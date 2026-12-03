package edu.poo.minimarket.controller;

import edu.poo.minimarket.model.Cliente;
import edu.poo.minimarket.repository.ClienteRepository;
import edu.poo.minimarket.view.ConsolaView;
import java.util.List;


public class ClienteController extends CrudController<Cliente> {

    private static final int VER_VENTAS = 6;

    private final ClienteRepository clienteRepository;

    /**
     * @param clienteRepository repositorio de clientes
     * @param vista             vista de consola
     */

    public ClienteController(ClienteRepository clienteRepository, ConsolaView vista) {
        super(clienteRepository, vista, "cliente");
        this.clienteRepository = clienteRepository;
    }

    @Override
    protected int leerOpcion() {
        return vista.leerOpcionMenuClientes();
    }

    @Override
    protected Cliente leerDatos(Cliente actual) {
        return vista.leerCliente(actual);
    }

    @Override
    protected List<String> validar(Cliente datos) {
        return Validador.validar(datos);
    }

    @Override
    protected void mostrar(List<Cliente> registros) {
        vista.mostrarClientes(registros);
    }

    @Override
    protected void ejecutarOpcionAdicional(int opcion) {
        if (opcion == VER_VENTAS) {
            verVentasDeCliente();
        } else {
            super.ejecutarOpcionAdicional(opcion);
        }
    }

    private void verVentasDeCliente() {
        int clienteId = vista.leerId("cliente");
        vista.mostrarVentas(clienteRepository.listarVentas(clienteId));
    }
}
