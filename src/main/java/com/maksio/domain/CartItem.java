package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
public class CartItem {
    private final Product product;
    private final ProductConfiguration configuration;
    private int quantity;

    CartItem(Product product, ProductConfiguration configuration, int quantity) {
        this.product = Validation.requireNonNullValue(product, "Product");
        this.configuration = Validation.requireNonNullValue(configuration, "Configuration");
        this.quantity = Validation.requirePositive(quantity, "Quantity");
    }

    void increaseQuantity(int additionalQuantity) {
        quantity += Validation.requirePositive(additionalQuantity, "Additional quantity");
    }

    boolean hasProduct(Product otherProduct) {
        return Objects.equals(product.getId(), otherProduct.getId());
    }

    boolean matches(Product otherProduct, ProductConfiguration otherConfiguration) {
        return hasProduct(otherProduct) && configuration.equals(otherConfiguration);
    }

    public BigDecimal getUnitPrice() {
        return product.getPrice().add(configuration.surcharge());
    }

    public BigDecimal getTotalPrice() {
        return getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
