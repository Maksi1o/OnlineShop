package com.maksio.repository;

import java.util.List;
import java.util.Optional;

/**
 * Common in-memory storage for entities identified by id.
 *
 * @param <T> type of stored entity
 */
public interface Repository<T> {
    /**
     * Saves entity and assigns its id.
     *
     * @param entity entity to save
     * @return saved entity with assigned id
     */
    T save(T entity);

    /**
     * Finds entity by id.
     *
     * @param id id of entity
     * @return found entity, or empty if there is no entity with given id
     */
    Optional<T> findById(Long id);

    /**
     * Returns all saved entities.
     *
     * @return list of entities, empty if nothing is saved
     */
    List<T> findAll();
}
