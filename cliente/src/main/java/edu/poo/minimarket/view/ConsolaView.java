package edu.poo.minimarket.view;

import edu.poo.minimarket.model.Cliente;
import edu.poo.minimarket.model.Producto;
import edu.poo.minimarket.model.Venta;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Vista de consola: solo muestra información y lee datos del usuario.
 * Es la única clase del cliente que usa {@code System.out} y {@code Scanner}.
 * No valida reglas de negocio: únicamente garantiza que lo escrito tenga el formato pedido
 * (número entero, decimal, sí/no).
 */
public class ConsolaView {

    private static final int ANCHO_NOMBRE = 28;
    private static final int ANCHO_TEXTO = 18;

    private final Scanner scanner = new Scanner(System.in);

    // ==================== MENÚS ====================

    /**
     * Muestra el menú principal y lee la opción elegida.
     *
     * @return número de la opción
     */
    public int leerOpcionMenuPrincipal() {
        return leerOpcionMenu("MINIMARKET",
                "1. Gestionar productos", "2. Gestionar clientes", "3. Gestionar ventas", "0. Salir");
    }

    /**
     * Muestra el menú de productos y lee la opción elegida.
     *
     * @return número de la opción
     */
    public int leerOpcionMenuProductos() {
        return leerOpcionMenu("PRODUCTOS",
                "1. Listar productos", "2. Consultar producto por id", "3. Registrar producto",
                "4. Reemplazar producto", "5. Eliminar producto",
                "6. Filtrar por categoría y estado", "0. Volver");
    }

    /**
     * Muestra el menú de clientes y lee la opción elegida.
     *
     * @return número de la opción
     */
    public int leerOpcionMenuClientes() {
        return leerOpcionMenu("CLIENTES",
                "1. Listar clientes", "2. Consultar cliente por id", "3. Registrar cliente",
                "4. Reemplazar cliente", "5. Eliminar cliente",
                "6. Ver ventas de un cliente", "0. Volver");
    }

    /**
     * Muestra el menú de ventas y lee la opción elegida.
     *
     * @return número de la opción
     */
    public int leerOpcionMenuVentas() {
        return leerOpcionMenu("VENTAS",
                "1. Listar ventas", "2. Consultar venta por id", "3. Registrar venta",
                "4. Reemplazar venta", "5. Eliminar venta", "0. Volver");
    }

    // ==================== LECTURA DE DATOS ====================

    /**
     * Pide un identificador.
     *
     * @param entidad nombre de lo que se identifica, por ejemplo "producto"
     * @return id escrito por el usuario
     */
    public int leerId(String entidad) {
        return leerEntero("Id de " + entidad, null);
    }

    /**
     * Pide los datos de un producto. Si se recibe uno existente, Enter conserva cada valor actual.
     *
     * @param actual producto que se edita, o null si se registra uno nuevo
     * @return producto con los datos escritos
     */
    public Producto leerProducto(Producto actual) {
        Producto base = actual == null ? new Producto() : actual;
        String nombre = leerTexto("Nombre", actual == null ? null : base.getNombre());
        String categoria = leerTexto("Categoría", actual == null ? null : base.getCategoria());
        double precio = leerDecimal("Precio unitario", actual == null ? null : base.getPrecioUnitario());
        int stock = leerEntero("Stock disponible", actual == null ? null : base.getStockDisponible());
        boolean activo = leerBooleano("¿Activo?", base.isActivo());
        return new Producto(nombre, categoria, precio, stock, activo);
    }

    /**
     * Pide los datos de un cliente. Si se recibe uno existente, Enter conserva cada valor actual.
     *
     * @param actual cliente que se edita, o null si se registra uno nuevo
     * @return cliente con los datos escritos
     */
    public Cliente leerCliente(Cliente actual) {
        String nombre = leerTexto("Nombre", actual == null ? null : actual.getNombre());
        String telefono = leerTexto("Teléfono", actual == null ? null : actual.getTelefono());
        String direccion = leerTexto("Dirección", actual == null ? null : actual.getDireccion());
        double saldo = leerDecimal("Saldo pendiente", actual == null ? 0.0 : actual.getSaldoPendiente());
        return new Cliente(nombre, telefono, direccion, saldo);
    }

    /**
     * Pide los datos de una venta. Si se recibe una existente, Enter conserva cada valor actual;
     * si es nueva, se sugiere la fecha y hora actuales y el estado "pagada".
     *
     * @param actual venta que se edita, o null si se registra una nueva
     * @return venta con los datos escritos
     */
    public Venta leerVenta(Venta actual) {
        String fechaSugerida = actual == null
                ? LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString()
                : actual.getFechaHora();
        String fecha = leerTexto("Fecha y hora", fechaSugerida);
        int cantidad = leerEntero("Cantidad", actual == null ? null : actual.getCantidad());
        double total = leerDecimal("Total a pagar", actual == null ? null : actual.getTotalPagar());
        String metodo = leerTexto("Método de pago", actual == null ? null : actual.getMetodoPago());
        String estado = leerTexto("Estado", actual == null ? "pagada" : actual.getEstado());
        int productoId = leerEntero("Id del producto", actual == null ? null : actual.getProductoId());
        int clienteId = leerEntero("Id del cliente", actual == null ? null : actual.getClienteId());
        return new Venta(fecha, cantidad, total, metodo, estado, productoId, clienteId);
    }

    /**
     * Pide la categoría para filtrar productos.
     *
     * @return la categoría escrita, o null si el usuario no quiere filtrar por categoría
     */
    public String leerCategoriaFiltro() {
        String categoria = pedir("Categoría (Enter = todas)", null);
        return categoria.isEmpty() ? null : categoria;
    }

    /**
     * Pide el estado para filtrar productos.
     *
     * @return TRUE para activos, FALSE para inactivos, o null para todos
     */
    public Boolean leerEstadoFiltro() {
        while (true) {
            String texto = pedir("Estado (1 = activos, 2 = inactivos, Enter = todos)", null);
            switch (texto) {
                case "" -> {
                    return null;
                }
                case "1" -> {
                    return Boolean.TRUE;
                }
                case "2" -> {
                    return Boolean.FALSE;
                }
                default -> mostrarError("Escriba 1, 2 o presione Enter.");
            }
        }
    }

    /**
     * Pide una confirmación sí/no.
     *
     * @param pregunta texto de la pregunta
     * @return true si el usuario confirma
     */
    public boolean confirmar(String pregunta) {
        return leerBooleano(pregunta, false);
    }

    // ==================== MENSAJES ====================

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto a mostrar
     */
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param mensaje descripción del error
     */
    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    /**
     * Muestra una lista de errores de validación, uno por línea.
     *
     * @param errores mensajes de error
     */
    public void mostrarErrores(List<String> errores) {
        System.out.println("Los datos no son válidos:");
        errores.forEach(error -> System.out.println("  - " + error));
    }

    // ==================== TABLAS ====================

    /**
     * Muestra productos en forma de tabla.
     *
     * @param productos productos a mostrar
     */
    public void mostrarProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No hay productos para mostrar.");
            return;
        }
        System.out.printf("%-5s %-" + ANCHO_NOMBRE + "s %-" + ANCHO_TEXTO + "s %14s %8s %-8s%n",
                "ID", "NOMBRE", "CATEGORÍA", "PRECIO", "STOCK", "ESTADO");
        for (Producto p : productos) {
            System.out.printf("%-5d %-" + ANCHO_NOMBRE + "s %-" + ANCHO_TEXTO + "s %14s %8d %-8s%n",
                    p.getId(), recortar(p.getNombre(), ANCHO_NOMBRE),
                    recortar(p.getCategoria(), ANCHO_TEXTO), dinero(p.getPrecioUnitario()),
                    p.getStockDisponible(), p.isActivo() ? "activo" : "inactivo");
        }
    }

    /**
     * Muestra clientes en forma de tabla.
     *
     * @param clientes clientes a mostrar
     */
    public void mostrarClientes(List<Cliente> clientes) {
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes para mostrar.");
            return;
        }
        System.out.printf("%-5s %-" + ANCHO_NOMBRE + "s %-14s %-" + ANCHO_NOMBRE + "s %14s%n",
                "ID", "NOMBRE", "TELÉFONO", "DIRECCIÓN", "SALDO");
        for (Cliente c : clientes) {
            System.out.printf("%-5d %-" + ANCHO_NOMBRE + "s %-14s %-" + ANCHO_NOMBRE + "s %14s%n",
                    c.getId(), recortar(c.getNombre(), ANCHO_NOMBRE), recortar(c.getTelefono(), 14),
                    recortar(c.getDireccion(), ANCHO_NOMBRE), dinero(c.getSaldoPendiente()));
        }
    }

    /**
     * Muestra ventas en forma de tabla.
     *
     * @param ventas ventas a mostrar
     */
    public void mostrarVentas(List<Venta> ventas) {
        if (ventas.isEmpty()) {
            System.out.println("No hay ventas para mostrar.");
            return;
        }
        System.out.printf("%-5s %-22s %6s %14s %-12s %-10s %9s %9s%n",
                "ID", "FECHA Y HORA", "CANT.", "TOTAL", "PAGO", "ESTADO", "PRODUCTO", "CLIENTE");
        for (Venta v : ventas) {
            System.out.printf("%-5d %-22s %6d %14s %-12s %-10s %9d %9d%n",
                    v.getId(), recortar(v.getFechaHora(), 22), v.getCantidad(),
                    dinero(v.getTotalPagar()), recortar(v.getMetodoPago(), 12),
                    recortar(v.getEstado(), 10), v.getProductoId(), v.getClienteId());
        }
    }

    // ==================== UTILIDADES PRIVADAS ====================

    private int leerOpcionMenu(String titulo, String... opciones) {
        System.out.println();
        System.out.println("===== " + titulo + " =====");
        for (String opcion : opciones) {
            System.out.println(opcion);
        }
        return leerEntero("Opción", null);
    }

    /** Muestra la etiqueta (con el valor sugerido, si existe) y devuelve lo escrito, sin espacios sobrantes. */
    private String pedir(String etiqueta, Object sugerido) {
        System.out.print(etiqueta + (sugerido == null ? "" : " [" + sugerido + "]") + ": ");
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException | IllegalStateException e) {
            throw new EntradaFinalizadaException();
        }
    }

    private String leerTexto(String etiqueta, String actual) {
        String texto = pedir(etiqueta, actual);
        return texto.isEmpty() && actual != null ? actual : texto;
    }

    private int leerEntero(String etiqueta, Integer actual) {
        while (true) {
            String texto = pedir(etiqueta, actual);
            if (texto.isEmpty() && actual != null) {
                return actual;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarError("Ingrese un número entero.");
            }
        }
    }

    private double leerDecimal(String etiqueta, Double actual) {
        while (true) {
            String texto = pedir(etiqueta, actual);
            if (texto.isEmpty() && actual != null) {
                return actual;
            }
            try {
                double valor = Double.parseDouble(texto.replace(',', '.'));
                if (Double.isFinite(valor)) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se informa abajo, junto con el caso de valores no finitos
            }
            mostrarError("Ingrese un número válido, por ejemplo 2500 o 2500.50.");
        }
    }

    private boolean leerBooleano(String etiqueta, boolean porDefecto) {
        String ayuda = etiqueta + " (s/n)";
        while (true) {
            String texto = pedir(ayuda, porDefecto ? "s" : "n").toLowerCase();
            switch (texto) {
                case "" -> {
                    return porDefecto;
                }
                case "s", "si", "sí" -> {
                    return true;
                }
                case "n", "no" -> {
                    return false;
                }
                default -> mostrarError("Responda s o n.");
            }
        }
    }

    private String dinero(double valor) {
        return "$" + String.format("%,.2f", valor);
    }

    private String recortar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "…";
    }
}
