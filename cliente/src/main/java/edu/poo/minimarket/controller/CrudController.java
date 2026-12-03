package edu.poo.minimarket.controller;

import edu.poo.minimarket.repository.CrudRepository;
import edu.poo.minimarket.view.ConsolaView;
import java.util.List;

/**
 * Controlador genérico con las cinco operaciones CRUD (opciones 1 a 5 del menú).
 * Cada recurso solo define cómo leer, validar y mostrar sus datos; las opciones
 * adicionales se agregan sobrescribiendo {@link #ejecutarOpcionAdicional(int)}.
 *
 * @param <T> tipo del modelo que gestiona el controlador
 */
public abstract class CrudController<T> extends ControladorMenu {

    private static final int LISTAR = 1;
    private static final int CONSULTAR = 2;
    private static final int REGISTRAR = 3;
    private static final int REEMPLAZAR = 4;
    private static final int ELIMINAR = 5;

    private final CrudRepository<T> repositorio;
    private final String entidad;

    /**
     * @param repositorio repositorio del recurso
     * @param vista       vista de consola
     * @param entidad     nombre en singular del recurso, por ejemplo "producto"
     */
    protected CrudController(CrudRepository<T> repositorio, ConsolaView vista, String entidad) {
        super(vista);
        this.repositorio = repositorio;
        this.entidad = entidad;
    }

    /**
     * Pide al usuario los datos del registro.
     *
     * @param actual registro que se edita, o null si es uno nuevo
     * @return registro con los datos escritos
     */
    protected abstract T leerDatos(T actual);

    /**
     * @param datos registro a validar
     * @return errores encontrados; vacía si los datos son válidos
     */
    protected abstract List<String> validar(T datos);

    /**
     * Muestra registros en pantalla.
     *
     * @param registros registros a mostrar
     */
    protected abstract void mostrar(List<T> registros);

    /**
     * Atiende las opciones del menú que no son CRUD. Por defecto informa que la opción no es válida.
     *
     * @param opcion número de la opción elegida
     */
    protected void ejecutarOpcionAdicional(int opcion) {
        vista.mostrarError("Opción no válida.");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case LISTAR -> listar();
            case CONSULTAR -> consultar();
            case REGISTRAR -> registrar();
            case REEMPLAZAR -> reemplazar();
            case ELIMINAR -> eliminar();
            default -> ejecutarOpcionAdicional(opcion);
        }
    }

    private void listar() {
        mostrar(repositorio.listar());
    }

    private void consultar() {
        mostrar(List.of(repositorio.buscarPorId(vista.leerId(entidad))));
    }

    private void registrar() {
        T datos = leerDatos(null);
        if (!sonValidos(datos)) {
            return;
        }
        T creado = repositorio.crear(datos);
        vista.mostrarMensaje("Registro de " + entidad + " creado con éxito:");
        mostrar(List.of(creado));
    }

    private void reemplazar() {
        int id = vista.leerId(entidad);
        T actual = repositorio.buscarPorId(id);
        vista.mostrarMensaje("Datos actuales (Enter conserva el valor entre corchetes):");
        mostrar(List.of(actual));
        T datos = leerDatos(actual);
        if (!sonValidos(datos)) {
            return;
        }
        T actualizado = repositorio.actualizar(id, datos);
        vista.mostrarMensaje("Registro de " + entidad + " actualizado con éxito:");
        mostrar(List.of(actualizado));
    }

    private void eliminar() {
        int id = vista.leerId(entidad);
        T actual = repositorio.buscarPorId(id);
        mostrar(List.of(actual));
        if (!vista.confirmar("¿Seguro que desea eliminar este registro de " + entidad + "?")) {
            vista.mostrarMensaje("Operación cancelada.");
            return;
        }
        repositorio.eliminar(id);
        vista.mostrarMensaje("Registro de " + entidad + " con id " + id + " eliminado.");
    }

    private boolean sonValidos(T datos) {
        List<String> errores = validar(datos);
        if (errores.isEmpty()) {
            return true;
        }
        vista.mostrarErrores(errores);
        return false;
    }
}
