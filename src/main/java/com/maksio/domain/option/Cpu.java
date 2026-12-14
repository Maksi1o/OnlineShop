package com.maksio.domain.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Cpu {
    I3(4, new BigDecimal("0.00")),
    RYZEN_5(6, new BigDecimal("250.00")),
    I5(10, new BigDecimal("300.00")),
    RYZEN_7(8, new BigDecimal("500.00")),
    I7(16, new BigDecimal("700.00")),
    RYZEN_9(12, new BigDecimal("900.00")),
    I9(24, new BigDecimal("1200.00"));

    private final int cores;
    private final BigDecimal surcharge;
}
