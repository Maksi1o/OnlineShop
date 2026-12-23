package com.maksio.domain;

import com.maksio.exception.InvalidDiscountCodeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountCodeTest {
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "  ")
    void shouldGiveNoDiscountWhenCodeIsNotTyped(String code) {
        DiscountCode discountCode = DiscountCode.fromCode(code);

        assertThat(discountCode).isEqualTo(DiscountCode.NONE);
    }

    @Test
    void shouldFindCodeIgnoringLetterCase() {
        DiscountCode discountCode = DiscountCode.fromCode("xMas10");

        assertThat(discountCode).isEqualTo(DiscountCode.XMAS10);
    }

    @Test
    void shouldThrowWhenOnlyPartOfCodeMatches() {
        assertThatThrownBy(() -> DiscountCode.fromCode("XMAS1"))
            .isInstanceOf(InvalidDiscountCodeException.class)
            .hasMessage("Discount code XMAS1 is invalid.");
    }
}
