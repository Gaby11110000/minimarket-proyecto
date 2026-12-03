package edu.poo.minimarket.controller;

import edu.poo.minimarket.repository.ApiException;
import edu.poo.minimarket.view.ConsolaView;
import edu.poo.minimarket.view.EntradaFinalizadaException;

/**
 * Base de todos los controladores con menú. Implementa el ciclo "leer opción, ejecutar"
 * (patrón Template Method) y garantiza que ningún error detenga el programa.
 */
public abstract class ControladorMenu {

    /** Opción que termina el menú actual. */
    protected static final int OPCION_SALIR = 0;

    protected final ConsolaView vista;

    /**
     * @param vista vista usada para leer opciones y mostrar resultados
     */
    protected ControladorMenu(ConsolaView vista) {
        this.vista = vista;
    }

    /**
     * Ejecuta el menú hasta que el usuario elija salir.
     */
    public void iniciar() {
        int opcion = leerOpcion();
        while (opcion != OPCION_SALIR) {
            ejecutarProtegido(opcion);
            opcion = leerOpcion();
        }
    }

    /**
     * @return opción elegida por el usuario en el menú de este controlador
     */
    protected abstract int leerOpcion();

    /**
     * Ejecuta la acción asociada a una opción distinta de salir.
     *
     * @param opcion número de la opción elegida
     */
    protected abstract void ejecutar(int opcion);

    private void ejecutarProtegido(int opcion) {
        try {
            ejecutar(opcion);
        } catch (EntradaFinalizadaException e) {
            throw e;
        } catch (ApiException e) {
            vista.mostrarError(e.getMessage());
        } catch (RuntimeException e) {
            vista.mostrarError("Ocurrió un error inesperado: " + e.getMessage());
        }
    }
}
