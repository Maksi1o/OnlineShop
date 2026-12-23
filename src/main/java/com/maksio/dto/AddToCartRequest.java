package com.maksio.dto;

import com.maksio.domain.configuration.ProductConfiguration;

public record AddToCartRequest(
    Long productId,
    ProductConfiguration configuration,
    int quantity
) {
}
