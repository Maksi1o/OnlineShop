package com.maksio.domain;

import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {
    private static final int STOCK = 3;

    private final Product charger = new Electronics("Charger", new BigDecimal("100"), STOCK);

    @ParameterizedTest
    @CsvSource({
        ", 100, 3, Name cannot be blank.",
        "Charger, , 3, Price cannot be null or negative.",
        "Charger, 100, -1, Available quantity cannot be negative."
    })
    void shouldThrowWhenProductDataIsInvalid(String name, BigDecimal price, int quantity, String expectedMessage) {
        assertThatThrownBy(() -> new Electronics(name, price, quantity))
            .isInstanceOf(ValidationException.class)
            .hasMessage(expectedMessage);
    }

    @Test
    void shouldKeepFirstIdWhenIdIsAssignedAgain() {
        charger.assignId(1L);

        assertThatThrownBy(() -> charger.assignId(2L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Id already assigned.");
        assertThat(charger.getId()).isEqualTo(1L);
    }

    @Test
    void shouldUpdatePriceAndAllowSoldOutStock() {
        charger.update(new BigDecimal("79.99"), 0);

        assertThat(charger.getPrice()).isEqualByComparingTo("79.99");
        assertThat(charger.getAvailableQuantity()).isZero();
    }

    @ParameterizedTest
    @CsvSource({
        "-0.01, 5, Price cannot be null or negative.",
        "79.999, 5, Price cannot have more than 2 decimal places.",
        "79.99, -1, Available quantity cannot be negative."
    })
    void shouldChangeNothingWhenUpdateIsInvalid(BigDecimal newPrice, int newQuantity, String expectedMessage) {
        assertThatThrownBy(() -> charger.update(newPrice, newQuantity))
            .isInstanceOf(ValidationException.class)
            .hasMessage(expectedMessage);
        assertThat(charger.getPrice()).isEqualByComparingTo("100");
        assertThat(charger.getAvailableQuantity()).isEqualTo(STOCK);
    }

    @ParameterizedTest
    @CsvSource({
        "1, 2",
        "3, 0"
    })
    void shouldDecreaseStockUpToLastItem(int quantity, int expectedStock) {
        charger.decreaseStock(quantity);

        assertThat(charger.getAvailableQuantity()).isEqualTo(expectedStock);
    }

    @Test
    void shouldKeepStockWhenOneItemIsMissing() {
        assertThatThrownBy(() -> charger.decreaseStock(STOCK + 1))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Charger: requested 4, available 3.");
        assertThat(charger.getAvailableQuantity()).isEqualTo(STOCK);
    }

    @Test
    void shouldThrowWhenDecreasingStockByZero() {
        assertThatThrownBy(() -> charger.decreaseStock(0))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Requested quantity must be positive.");
    }
}
