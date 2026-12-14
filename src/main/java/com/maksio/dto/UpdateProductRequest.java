package com.maksio.dto;

import java.math.BigDecimal;

public record UpdateProductRequest(
    BigDecimal price,
    int availableQuantity
) {
}
