package com.maksio.domain;

import com.maksio.exception.OrderProcessingException;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Order {
    private static final BigDecimal ZERO_TOTAL = new BigDecimal("0.00");

    private final Customer customer;
    private final List<OrderItem> items;
    private final BigDecimal totalPrice;
    private final LocalDateTime createdAt;
    private Long id;
    private OrderStatus status = OrderStatus.NEW;

    public Order(Customer customer, List<OrderItem> items, LocalDateTime createdAt) {
        this.customer = Validation.requireNonNullValue(customer, "Customer");
        this.items = List.copyOf(Validation.requireNotEmpty(items, "Order items"));
        this.createdAt = Validation.requireNonNullValue(createdAt, "Created at");
        this.totalPrice = calculateTotalPrice(this.items);
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Id already assigned.");
        }
        this.id = Validation.requireNonNullValue(id, "Id");
    }

    private static BigDecimal calculateTotalPrice(List<OrderItem> items) {
        return items.stream()
            .map(OrderItem::totalPrice)
            .reduce(ZERO_TOTAL, BigDecimal::add);
    }

    public void markProcessed() {
        if (this.status == OrderStatus.PROCESSED) {
            throw new OrderProcessingException(id, "is already processed");
        }
        this.status = OrderStatus.PROCESSED;
    }
}
