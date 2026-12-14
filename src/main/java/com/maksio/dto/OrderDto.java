package com.maksio.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(
    Long id,
    Long customerId,
    String customerName,
    String customerEmail,
    List<OrderItemDto> items,
    BigDecimal totalPrice,
    LocalDateTime createdAt
) {
}
