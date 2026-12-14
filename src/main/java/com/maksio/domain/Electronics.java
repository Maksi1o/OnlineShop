package com.maksio.domain;

import com.maksio.domain.configuration.NoConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class Electronics extends Product {
    public Electronics(String name, BigDecimal price, int availableQuantity) {
        super(name, price, availableQuantity);
    }

    @Override
    public ProductType getType() {
        return ProductType.ELECTRONICS;
    }

    @Override
    public Map<String, List<String>> getAllowedOptions() {
        return Map.of();
    }

    @Override
    public void validateConfiguration(ProductConfiguration configuration) {
        requireConfigurationType(configuration, NoConfiguration.class);
    }
}
