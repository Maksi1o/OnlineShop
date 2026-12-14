package com.maksio.domain.configuration;

import java.math.BigDecimal;

public record NoConfiguration() implements ProductConfiguration {
    private static final BigDecimal NO_SURCHARGE = new BigDecimal("0.00");

    @Override
    public BigDecimal surcharge() {
        return NO_SURCHARGE;
    }
}
