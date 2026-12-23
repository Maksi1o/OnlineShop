package com.maksio.dto;

import com.maksio.domain.Smartphone;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;

import java.math.BigDecimal;
import java.util.Set;

public record CreateSmartphoneRequest(
    String name,
    BigDecimal price,
    int availableQuantity,
    Set<Color> allowedColors,
    Set<Battery> allowedBatteries,
    Set<Accessory> allowedAccessories
) implements CreateProductRequest {
    @Override
    public Smartphone toProduct() {
        return new Smartphone(name, price, availableQuantity, allowedColors, allowedBatteries, allowedAccessories);
    }
}
