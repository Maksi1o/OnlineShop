package com.maksio.domain.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Accessory {
    SCREEN_PROTECTOR(new BigDecimal("0.00")),
    CHARGER(new BigDecimal("100.00")),
    CASE(new BigDecimal("150.00")),
    CAR_HOLDER(new BigDecimal("300.00"));

    private final BigDecimal price;
}
