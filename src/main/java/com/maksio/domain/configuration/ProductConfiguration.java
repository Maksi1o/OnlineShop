package com.maksio.domain.configuration;

import java.math.BigDecimal;

public sealed interface ProductConfiguration permits ComputerConfiguration, SmartphoneConfiguration, NoConfiguration {
    ProductConfiguration NONE = new NoConfiguration();

    BigDecimal surcharge();

    String describe();
}
