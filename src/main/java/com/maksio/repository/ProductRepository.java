package com.maksio.repository;

import com.maksio.domain.Product;

/**
 * Storage for products, kept in separate table for each product type.
 */
public interface ProductRepository extends Repository<Product> {
    /**
     * Deletes product with given id. Does nothing if product does not exist.
     *
     * @param id id of product to delete
     */
    void deleteById(Long id);
}
