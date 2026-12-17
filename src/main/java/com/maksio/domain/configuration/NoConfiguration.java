package com.maksio.domain.configuration;

import java.math.BigDecimal;

public record NoConfiguration() implements ProductConfiguration {
    private static final BigDecimal NO_SURCHARGE = new BigDecimal("0.00");
    private static final String NO_DESCRIPTION = "none";

    @Override
    public BigDecimal surcharge() {
        return NO_SURCHARGE;
    }

    @Override
    public String describe() {
        return NO_DESCRIPTION;
    }
}
