package edu.poo.minimarket.controller;

import edu.poo.minimarket.model.Cliente;
import edu.poo.minimarket.model.Producto;
import edu.poo.minimarket.model.Venta;
import java.util.ArrayList;
import java.util.List;

/**
 * Valida en el cliente las mismas reglas que define la API en models.py,
 * para avisar al usuario antes de enviar la petición. La API vuelve a validar.
 */
public final class Validador {

    private Validador() {
    }

    /**
     * @param producto producto a validar
     * @return lista de errores encontrados; vacía si el producto es válido
     */
    public static List<String> validar(Producto producto) {
        List<String> errores = new ArrayList<>();
        validarLongitud(errores, "El nombre", producto.getNombre(), 2, 100);
        validarLongitud(errores, "La categoría", producto.getCategoria(), 2, 60);
        validarMayorQueCero(errores, "El precio unitario", producto.getPrecioUnitario());
        validarNoNegativo(errores, "El stock disponible", producto.getStockDisponible());
        return errores;
    }

    /**
     * @param cliente cliente a validar
     * @return lista de errores encontrados; vacía si el cliente es válido
     */
    public static List<String> validar(Cliente cliente) {
        List<String> errores = new ArrayList<>();
        validarLongitud(errores, "El nombre", cliente.getNombre(), 2, 100);
        validarLongitud(errores, "El teléfono", cliente.getTelefono(), 7, 20);
        validarLongitud(errores, "La dirección", cliente.getDireccion(), 3, 150);
        validarNoNegativo(errores, "El saldo pendiente", cliente.getSaldoPendiente());
        return errores;
    }

    /**
     * @param venta venta a validar
     * @return lista de errores encontrados; vacía si la venta es válida
     */
    public static List<String> validar(Venta venta) {
        List<String> errores = new ArrayList<>();
        validarLongitud(errores, "La fecha y hora", venta.getFechaHora(), 5, 40);
        validarMayorQueCero(errores, "La cantidad", venta.getCantidad());
        validarMayorQueCero(errores, "El total a pagar", venta.getTotalPagar());
        validarLongitud(errores, "El método de pago", venta.getMetodoPago(), 3, 30);
        validarLongitud(errores, "El estado", venta.getEstado(), 3, 30);
        validarMayorQueCero(errores, "El id del producto", venta.getProductoId());
        validarMayorQueCero(errores, "El id del cliente", venta.getClienteId());
        return errores;
    }

    private static void validarLongitud(List<String> errores, String campo, String valor,
                                        int minimo, int maximo) {
        int longitud = valor == null ? 0 : valor.length();
        if (longitud < minimo || longitud > maximo) {
            errores.add(campo + " debe tener entre " + minimo + " y " + maximo + " caracteres");
        }
    }

    private static void validarMayorQueCero(List<String> errores, String campo, double valor) {
        if (valor <= 0) {
            errores.add(campo + " debe ser mayor que 0");
        }
    }

    private static void validarNoNegativo(List<String> errores, String campo, double valor) {
        if (valor < 0) {
            errores.add(campo + " no puede ser negativo");
        }
    }
}
