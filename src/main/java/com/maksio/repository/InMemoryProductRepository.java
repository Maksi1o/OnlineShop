package com.maksio.repository;

import com.maksio.domain.Product;
import com.maksio.domain.ProductType;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<ProductType, Map<Long, Product>> tables = new EnumMap<>(ProductType.class);
    private long idCounter = 1L;

    public InMemoryProductRepository() {
        Arrays.stream(ProductType.values())
            .forEach(type -> tables.put(type, new TreeMap<>()));
    }

    @Override
    public Product save(Product product) {
        product.assignId(idCounter);
        tables.get(product.getType()).put(idCounter, product);
        idCounter++;
        return product;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return tables.values().stream()
            .map(table -> table.get(id))
            .filter(Objects::nonNull)
            .findFirst();
    }

    @Override
    public List<Product> findAll() {
        return tables.values().stream()
            .flatMap(table -> table.values().stream())
            .sorted(Comparator.comparing(Product::getId))
            .toList();
    }

    @Override
    public void deleteById(Long id) {
        tables.values().forEach(table -> table.remove(id));
    }
}
