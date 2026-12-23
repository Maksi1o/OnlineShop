package com.maksio.mapper;

import com.maksio.domain.Product;
import com.maksio.dto.ProductDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductMapper {
    public static ProductDto toDto(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        return new ProductDto(
            product.getId(),
            product.getType(),
            product.getName(),
            product.getPrice(),
            product.getAvailableQuantity(),
            product.getAllowedOptions()
        );
    }
}
