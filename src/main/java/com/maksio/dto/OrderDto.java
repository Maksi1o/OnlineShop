package com.maksio.dto;

import com.maksio.domain.DiscountCode;
import com.maksio.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(
    Long id,
    Long customerId,
    String customerName,
    String customerEmail,
    List<OrderItemDto> items,
    BigDecimal subtotalPrice,
    DiscountCode discountCode,
    BigDecimal totalPrice,
    LocalDateTime createdAt,
    OrderStatus status
) {
}
