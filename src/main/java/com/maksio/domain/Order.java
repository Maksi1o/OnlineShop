package com.maksio.domain;

import com.maksio.exception.OrderProcessingException;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Placed order. Keeps snapshot of cart items, customer and prices at moment of ordering.
 * Total price is calculated once, with discount applied.
 */
@Getter
public class Order {
    private static final BigDecimal ZERO_TOTAL = new BigDecimal("0.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final Customer customer;
    private final List<OrderItem> items;
    private final BigDecimal subtotalPrice;
    private final DiscountCode discountCode;
    private final BigDecimal totalPrice;
    private final LocalDateTime createdAt;
    private Long id;
    private volatile OrderStatus status = OrderStatus.NEW;

    public Order(Customer customer, List<OrderItem> items, LocalDateTime createdAt, DiscountCode discountCode) {
        this.customer = Validation.requireNonNullValue(customer, "Customer");
        this.items = List.copyOf(Validation.requireNotEmpty(items, "Order items"));
        this.subtotalPrice = calculateSubtotalPrice(this.items);
        this.createdAt = Validation.requireNonNullValue(createdAt, "Created at");
        this.discountCode = Validation.requireNonNullValue(discountCode, "Discount code");
        this.totalPrice = applyDiscount(subtotalPrice, discountCode);
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Id already assigned.");
        }
        this.id = Validation.requireNonNullValue(id, "Id");
    }

    /**
     * Marks order as processed. Synchronized, so order cannot be processed twice at same time.
     *
     * @throws OrderProcessingException if order is already processed
     */
    public synchronized void markProcessed() {
        if (this.status == OrderStatus.PROCESSED) {
            throw new OrderProcessingException(id, "is already processed");
        }
        this.status = OrderStatus.PROCESSED;
    }

    private static BigDecimal calculateSubtotalPrice(List<OrderItem> items) {
        return items.stream()
            .map(OrderItem::totalPrice)
            .reduce(ZERO_TOTAL, BigDecimal::add);
    }

    private static BigDecimal applyDiscount(BigDecimal subtotalPrice, DiscountCode discountCode) {
        BigDecimal discount = subtotalPrice.multiply(discountCode.getPercent())
            .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return subtotalPrice.subtract(discount);
    }
}
