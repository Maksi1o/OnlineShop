package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Cart {
    private static final BigDecimal EMPTY_CART_TOTAL = new BigDecimal("0.00");

    @Getter
    private final Long customerId;
    private final List<CartItem> items = new ArrayList<>();

    public Cart(Long customerId) {
        this.customerId = Validation.requireNonNullValue(customerId, "Customer id");
    }

    public void addItem(Product product, ProductConfiguration configuration, int quantity) {
        Validation.requireNonNullValue(product, "Product");
        Validation.requireNonNullValue(product.getId(), "Product id");
        Validation.requireNonNullValue(configuration, "Configuration");
        Validation.requirePositive(quantity, "Quantity");
        product.validateConfiguration(configuration);
        product.requireInStock(quantityInCart(product) + quantity);
        findItem(product, configuration).ifPresentOrElse(
            item -> item.increaseQuantity(quantity),
            () -> items.add(new CartItem(product, configuration, quantity)));
    }

    public void removeItem(int index) {
        Validation.requireIndex(index, items.size(), "Item index");
        items.remove(index);
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public BigDecimal getTotalPrice() {
        return items.stream()
            .map(CartItem::getTotalPrice)
            .reduce(EMPTY_CART_TOTAL, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private int quantityInCart(Product product) {
        return items.stream()
            .filter(item -> item.hasProduct(product))
            .mapToInt(CartItem::getQuantity)
            .sum();
    }

    private Optional<CartItem> findItem(Product product, ProductConfiguration configuration) {
        return items.stream()
            .filter(item -> item.matches(product, configuration))
            .findFirst();
    }
}
