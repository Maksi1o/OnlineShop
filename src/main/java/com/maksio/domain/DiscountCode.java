package com.maksio.domain;

import com.maksio.exception.InvalidDiscountCodeException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Discount codes with their percent off.
 */
@Getter
@RequiredArgsConstructor
public enum DiscountCode {
    NONE(new BigDecimal("0")),
    XMAS10(new BigDecimal("10"));

    private final BigDecimal percent;

    /**
     * Finds discount code by text typed by customer, ignoring letter case.
     *
     * @param code text typed by customer
     * @return matching discount code, NONE if text is null or blank
     * @throws InvalidDiscountCodeException if there is no such code
     */
    public static DiscountCode fromCode(String code) {
        if (code == null || code.isBlank()) {
            return NONE;
        }
        return Arrays.stream(values())
            .filter(discountCode -> discountCode.name().equalsIgnoreCase(code))
            .findFirst()
            .orElseThrow(() -> new InvalidDiscountCodeException(code));
    }
}
