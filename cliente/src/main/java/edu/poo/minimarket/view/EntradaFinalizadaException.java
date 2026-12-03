package edu.poo.minimarket.view;

/**
 * Se lanza cuando la entrada estándar se cierra y ya no es posible leer más datos del usuario.
 */
public class EntradaFinalizadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Crea la excepción con un mensaje fijo. */
    public EntradaFinalizadaException() {
        super("La entrada de datos se cerró");
    }
}
