package com.maksio.domain.configuration;

import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.validator.Validation;

import java.math.BigDecimal;
import java.util.Set;

public record SmartphoneConfiguration(Color color, Battery battery, Set<Accessory> accessories)
    implements ProductConfiguration {
    public SmartphoneConfiguration {
        Validation.requireNonNullValue(color, "Color");
        Validation.requireNonNullValue(battery, "Battery");
        accessories = Set.copyOf(Validation.requireNoNullElements(accessories, "Accessories"));
    }

    @Override
    public BigDecimal surcharge() {
        return accessories.stream()
            .map(Accessory::getPrice)
            .reduce(battery.getSurcharge(), BigDecimal::add);
    }

    @Override
    public String describe() {
        return color + " / " + battery + " / " + accessories.stream()
            .sorted()
            .toList();
    }
}
