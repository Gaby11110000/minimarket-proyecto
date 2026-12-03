package edu.poo.minimarket.repository;

/**
 * Error ocurrido al comunicarse con la API.
 */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int codigoEstado;

    /**
     * @param codigoEstado código HTTP recibido, o 0 si no hubo respuesta
     * @param mensaje      descripción del error pensada para el usuario
     */
    public ApiException(int codigoEstado, String mensaje) {
        super(mensaje);
        this.codigoEstado = codigoEstado;
    }

    /**
     * @return código HTTP recibido, o 0 si no hubo respuesta de la API
     */
    public int getCodigoEstado() {
        return codigoEstado;
    }
}
