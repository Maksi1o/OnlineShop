package com.maksio.repository;

import com.maksio.domain.Product;

public interface ProductRepository extends Repository<Product> {
    void deleteById(Long id);
}
