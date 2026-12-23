package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.ValidationException;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Product sold in shop: computer, smartphone or other electronics.
 * Knows which configuration options customer can choose and guards its stock.
 */
@Getter
public abstract sealed class Product permits Computer, Smartphone, Electronics {
    private final String name;
    private BigDecimal price;
    private int availableQuantity;
    private Long id;

    protected Product(String name, BigDecimal price, int availableQuantity) {
        this.name = Validation.requireNotBlank(name, "Name");
        this.price = Validation.requireMoney(price, "Price");
        this.availableQuantity = Validation.requireNonNegative(availableQuantity, "Available quantity");
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Id already assigned.");
        }
        this.id = Validation.requireNonNullValue(id, "Id");
    }

    public void update(BigDecimal newPrice, int newAvailableQuantity) {
        Validation.requireNonNegative(newAvailableQuantity, "Available quantity");
        price = Validation.requireMoney(newPrice, "Price");
        availableQuantity = newAvailableQuantity;
    }

    public abstract ProductType getType();

    public abstract Map<String, List<String>> getAllowedOptions();

    /**
     * Checks if chosen configuration fits this product.
     *
     * @param configuration configuration chosen by customer
     * @throws InvalidConfigurationException if configuration has wrong type or option is not allowed
     */
    public abstract void validateConfiguration(ProductConfiguration configuration);

    /**
     * Checks if requested quantity is available in stock. Does not change stock.
     *
     * @param requestedQuantity quantity customer wants
     * @throws ValidationException        if requested quantity is not positive
     * @throws InsufficientStockException if requested quantity is bigger than available
     */
    public void requireInStock(int requestedQuantity) {
        Validation.requirePositive(requestedQuantity, "Requested quantity");
        if (requestedQuantity > availableQuantity) {
            throw new InsufficientStockException(name, requestedQuantity, availableQuantity);
        }
    }

    /**
     * Decreases stock by given quantity.
     *
     * @param quantity quantity to take from stock
     * @throws ValidationException        if quantity is not positive
     * @throws InsufficientStockException if quantity is bigger than available
     */
    public void decreaseStock(int quantity) {
        requireInStock(quantity);
        availableQuantity -= quantity;
    }

    protected <T extends ProductConfiguration> T requireConfigurationType(ProductConfiguration configuration,
                                                                          Class<T> configurationType) {
        if (!configurationType.isInstance(configuration)) {
            throw InvalidConfigurationException.wrongType(name);
        }
        return configurationType.cast(configuration);
    }

    protected <T> void requireAllowed(Set<T> allowedValues, T chosenValue, String optionName) {
        if (!allowedValues.contains(chosenValue)) {
            throw InvalidConfigurationException.notAllowed(optionName, chosenValue, name);
        }
    }

    protected static <E extends Enum<E>> List<String> sortedNames(Set<E> options) {
        return options.stream()
            .sorted()
            .map(Enum::name)
            .toList();
    }
}
