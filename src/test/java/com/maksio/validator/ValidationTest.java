package com.maksio.validator;

import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidationTest {
    private static final String FIELD_NAME = "Price";

    @ParameterizedTest
    @CsvSource({
        "0, 0.00",
        "10.000, 10.00"
    })
    void shouldKeepMoneyWithTwoDecimalPlaces(BigDecimal value, String expectedMoney) {
        BigDecimal money = Validation.requireMoney(value, FIELD_NAME);

        assertThat(money).hasToString(expectedMoney);
    }

    @Test
    void shouldThrowWhenMoneyHasThreeDecimalPlaces() {
        BigDecimal value = new BigDecimal("0.001");

        assertThatThrownBy(() -> Validation.requireMoney(value, FIELD_NAME))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Price cannot have more than 2 decimal places.");
    }

    @Test
    void shouldThrowWhenCollectionContainsNull() {
        List<String> values = Arrays.asList("first", null);

        assertThatThrownBy(() -> Validation.requireNotEmpty(values, "Values"))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Values cannot contain null.");
    }
}
