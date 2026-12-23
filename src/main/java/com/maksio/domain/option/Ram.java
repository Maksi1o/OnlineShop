package com.maksio.domain.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Ram {
    GB_8(8, new BigDecimal("0.00")),
    GB_16(16, new BigDecimal("200.00")),
    GB_32(32, new BigDecimal("600.00"));

    private final int gigabytes;
    private final BigDecimal surcharge;
}
