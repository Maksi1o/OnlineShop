package com.maksio.domain;

import com.maksio.exception.ValidationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {
    @ParameterizedTest
    @CsvSource({
        "'  ', jaro@shop.com, Customer name cannot be blank.",
        "Jaro, '  ', Customer email cannot be blank."
    })
    void shouldThrowWhenInvoiceDataIsBlank(String name, String email, String expectedMessage) {
        assertThatThrownBy(() -> new Customer(1L, name, email))
            .isInstanceOf(ValidationException.class)
            .hasMessage(expectedMessage);
    }
}
