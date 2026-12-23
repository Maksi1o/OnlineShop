package com.maksio.mapper;

import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.dto.OrderDto;
import com.maksio.dto.OrderItemDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderMapper {
    public static OrderDto toDto(Order order) {
        Objects.requireNonNull(order, "Order cannot be null.");
        return new OrderDto(
            order.getId(),
            order.getCustomer().id(),
            order.getCustomer().name(),
            order.getCustomer().email(),
            order.getItems().stream()
                .map(OrderMapper::toItemDto)
                .toList(),
            order.getSubtotalPrice(),
            order.getDiscountCode(),
            order.getTotalPrice(),
            order.getCreatedAt(),
            order.getStatus()
        );
    }

    public static OrderItemDto toItemDto(OrderItem item) {
        Objects.requireNonNull(item, "Order item cannot be null.");
        return new OrderItemDto(
            item.productId(),
            item.productName(),
            item.configuration(),
            item.quantity(),
            item.unitPrice(),
            item.totalPrice()
        );
    }
}
