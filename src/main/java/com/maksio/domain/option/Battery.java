package com.maksio.domain.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum Battery {
    MAH_2400(2400, new BigDecimal("0.00")),
    MAH_3000(3000, new BigDecimal("300.00")),
    MAH_4000(4000, new BigDecimal("600.00"));

    private final int capacityMah;
    private final BigDecimal surcharge;
}
