package com.maksio.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(
    Long customerId,
    List<CartItemDto> items,
    BigDecimal totalPrice
) {
}
