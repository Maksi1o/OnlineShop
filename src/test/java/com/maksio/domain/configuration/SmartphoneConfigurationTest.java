package com.maksio.domain.configuration;

import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SmartphoneConfigurationTest {
    @Test
    void shouldAddBatteryAndAllAccessoriesToSurcharge() {
        SmartphoneConfiguration configuration = new SmartphoneConfiguration(
            Color.BLACK, Battery.MAH_4000, Set.of(Accessory.CHARGER, Accessory.CASE));

        BigDecimal surcharge = configuration.surcharge();

        assertThat(surcharge).isEqualByComparingTo("850.00");
    }

    @Test
    void shouldDescribeAccessoriesInFixedOrder() {
        SmartphoneConfiguration configuration =
            new SmartphoneConfiguration(Color.BLUE, Battery.MAH_3000, Set.of(Accessory.values()));

        String description = configuration.describe();

        assertThat(description)
            .isEqualTo("BLUE / MAH_3000 / [SCREEN_PROTECTOR, CHARGER, CASE, CAR_HOLDER]");
    }

    @Test
    void shouldKeepAccessoriesWhenGivenSetChangesLater() {
        Set<Accessory> accessories = EnumSet.of(Accessory.CASE);
        SmartphoneConfiguration configuration =
            new SmartphoneConfiguration(Color.BLACK, Battery.MAH_3000, accessories);

        accessories.add(Accessory.CAR_HOLDER);

        assertThat(configuration.accessories()).containsExactly(Accessory.CASE);
    }

    @Test
    void shouldThrowWhenAccessoriesAreMissing() {
        assertThatThrownBy(() -> new SmartphoneConfiguration(Color.BLACK, Battery.MAH_3000, null))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Accessories cannot be null.");
    }
}
