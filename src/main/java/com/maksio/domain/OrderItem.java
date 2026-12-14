package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.validator.Validation;

import java.math.BigDecimal;

public record OrderItem(
    Long productId,
    String productName,
    ProductConfiguration configuration,
    BigDecimal unitPrice,
    int quantity
) {
    public OrderItem {
        Validation.requireNonNullValue(productId, "Product id");
        Validation.requireNotBlank(productName, "Product name");
        Validation.requireNonNullValue(configuration, "Configuration");
        unitPrice = Validation.requireMoney(unitPrice, "Unit price");
        Validation.requirePositive(quantity, "Quantity");
    }

    public static OrderItem from(CartItem cartItem) {
        Validation.requireNonNullValue(cartItem, "Cart item");
        return new OrderItem(
            cartItem.getProduct().getId(),
            cartItem.getProduct().getName(),
            cartItem.getConfiguration(),
            cartItem.getUnitPrice(),
            cartItem.getQuantity()
        );
    }

    public BigDecimal totalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
