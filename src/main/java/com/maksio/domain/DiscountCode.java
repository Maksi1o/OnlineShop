package com.maksio.domain;

import com.maksio.exception.InvalidDiscountCodeException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum DiscountCode {
    NONE(new BigDecimal("0")),
    XMAS10(new BigDecimal("10"));

    private final BigDecimal percent;

    public static DiscountCode fromCode(String code) {
        if (code.isBlank()) {
            return NONE;
        }
        return Arrays.stream(values())
            .filter(discountCode -> discountCode.name().equalsIgnoreCase(code))
            .findFirst()
            .orElseThrow(() -> new InvalidDiscountCodeException(code));
    }
}

