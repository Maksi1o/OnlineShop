package com.maksio.dto;

import com.maksio.domain.ProductType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductDto(
    Long id,
    ProductType type,
    String name,
    BigDecimal price,
    int availableQuantity,
    Map<String, List<String>> allowedOptions
) {
}
