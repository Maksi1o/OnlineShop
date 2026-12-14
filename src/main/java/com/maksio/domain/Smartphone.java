package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.configuration.SmartphoneConfiguration;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
public final class Smartphone extends Product {
    private static final String COLOR_OPTION = "Color";
    private static final String BATTERY_OPTION = "Battery";
    private static final String ACCESSORY_OPTION = "Accessory";

    private final Set<Color> allowedColors;
    private final Set<Battery> allowedBatteries;
    private final Set<Accessory> allowedAccessories;

    public Smartphone(String name, BigDecimal price, int availableQuantity,
                      Set<Color> allowedColors, Set<Battery> allowedBatteries, Set<Accessory> allowedAccessories) {
        super(name, price, availableQuantity);
        this.allowedColors = Set.copyOf(Validation.requireNotEmpty(allowedColors, "Allowed colors"));
        this.allowedBatteries = Set.copyOf(Validation.requireNotEmpty(allowedBatteries, "Allowed batteries"));
        this.allowedAccessories =
                Set.copyOf(Validation.requireNoNullElements(allowedAccessories, "Allowed accessories"));
    }

    @Override
    public ProductType getType() {
        return ProductType.SMARTPHONE;
    }

    @Override
    public Map<String, List<String>> getAllowedOptions() {
        return Map.of(
                COLOR_OPTION, sortedNames(allowedColors),
                BATTERY_OPTION, sortedNames(allowedBatteries),
                ACCESSORY_OPTION, sortedNames(allowedAccessories));
    }

    @Override
    public void validateConfiguration(ProductConfiguration configuration) {
        SmartphoneConfiguration smartphoneConfiguration =
                requireConfigurationType(configuration, SmartphoneConfiguration.class);
        requireAllowed(allowedColors, smartphoneConfiguration.color(), COLOR_OPTION);
        requireAllowed(allowedBatteries, smartphoneConfiguration.battery(), BATTERY_OPTION);
        smartphoneConfiguration.accessories()
                .forEach(accessory -> requireAllowed(allowedAccessories, accessory, ACCESSORY_OPTION));
    }
}
