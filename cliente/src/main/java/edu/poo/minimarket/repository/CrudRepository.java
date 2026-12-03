package edu.poo.minimarket.repository;

import java.util.List;

/**
 * Operaciones básicas disponibles para cualquier recurso de la API.
 *
 * @param <T> tipo del modelo que administra el repositorio
 */
public interface CrudRepository<T> {

    /**
     * @return todos los registros del recurso
     */
    List<T> listar();

    /**
     * @param id identificador del registro
     * @return el registro encontrado
     * @throws ApiException si no existe o la API falla
     */
    T buscarPorId(int id);

    /**
     * @param entidad datos del nuevo registro
     * @return el registro creado, con su id asignado
     * @throws ApiException si los datos son inválidos o la API falla
     */
    T crear(T entidad);

    /**
     * @param id      identificador del registro que se reemplaza
     * @param entidad nuevos datos completos del registro
     * @return el registro actualizado
     * @throws ApiException si no existe, los datos son inválidos o la API falla
     */
    T actualizar(int id, T entidad);

    /**
     * @param id identificador del registro que se elimina
     * @throws ApiException si no existe, tiene dependencias o la API falla
     */
    void eliminar(int id);
}
