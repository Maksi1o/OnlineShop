package com.maksio.dto;

import com.maksio.domain.Electronics;

import java.math.BigDecimal;

public record CreateElectronicsRequest(
    String name,
    BigDecimal price,
    int availableQuantity
) implements CreateProductRequest {
    @Override
    public Electronics toProduct() {
        return new Electronics(name, price, availableQuantity);
    }
}
