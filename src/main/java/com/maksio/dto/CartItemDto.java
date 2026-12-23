package com.maksio.dto;

import com.maksio.domain.configuration.ProductConfiguration;

import java.math.BigDecimal;

public record CartItemDto(
    Long productId,
    String productName,
    ProductConfiguration configuration,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice
) {
}
