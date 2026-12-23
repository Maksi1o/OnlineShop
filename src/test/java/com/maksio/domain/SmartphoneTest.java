package com.maksio.domain;

import com.maksio.domain.configuration.SmartphoneConfiguration;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class SmartphoneTest {
    @ParameterizedTest
    @MethodSource("notAllowedConfigurations")
    void shouldThrowWhenChosenOptionIsNotAllowed(SmartphoneConfiguration configuration, String expectedMessage) {
        Smartphone phone = createPhone(
            Set.of(Color.BLACK), Set.of(Battery.MAH_3000), Set.of(Accessory.CASE));

        assertThatThrownBy(() -> phone.validateConfiguration(configuration))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage(expectedMessage);
    }

    @Test
    void shouldAcceptPhoneSoldWithoutAccessories() {
        Smartphone phone = createPhone(Set.of(Color.BLACK), Set.of(Battery.MAH_3000), Set.of());
        SmartphoneConfiguration configuration =
            new SmartphoneConfiguration(Color.BLACK, Battery.MAH_3000, Set.of());

        assertThatCode(() -> phone.validateConfiguration(configuration)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @MethodSource("incompleteOffers")
    void shouldThrowWhenRequiredOptionIsNotOffered(Set<Color> colors, Set<Battery> batteries,
                                                   String expectedMessage) {
        assertThatThrownBy(() -> createPhone(colors, batteries, Set.of()))
            .isInstanceOf(ValidationException.class)
            .hasMessage(expectedMessage);
    }

    @Test
    void shouldListOptionsInFixedOrder() {
        Smartphone phone = createPhone(
            Set.of(Color.values()), Set.of(Battery.values()), Set.of(Accessory.values()));

        Map<String, List<String>> options = phone.getAllowedOptions();

        assertThat(options).containsOnlyKeys("Color", "Battery", "Accessory");
        assertThat(options.get("Color")).containsExactly("BLACK", "WHITE", "BLUE");
        assertThat(options.get("Battery")).containsExactly("MAH_2400", "MAH_3000", "MAH_4000");
        assertThat(options.get("Accessory"))
            .containsExactly("SCREEN_PROTECTOR", "CHARGER", "CASE", "CAR_HOLDER");
    }

    @Test
    void shouldKeepOfferWhenGivenSetsChangeLater() {
        Set<Color> colors = EnumSet.of(Color.BLACK);
        Set<Battery> batteries = EnumSet.of(Battery.MAH_3000);
        Set<Accessory> accessories = EnumSet.of(Accessory.CASE);
        Smartphone phone = createPhone(colors, batteries, accessories);

        colors.add(Color.BLUE);
        batteries.add(Battery.MAH_4000);
        accessories.add(Accessory.CHARGER);

        assertThat(phone.getAllowedColors()).containsExactly(Color.BLACK);
        assertThat(phone.getAllowedBatteries()).containsExactly(Battery.MAH_3000);
        assertThat(phone.getAllowedAccessories()).containsExactly(Accessory.CASE);
    }

    private static Stream<Arguments> notAllowedConfigurations() {
        return Stream.of(
            arguments(
                new SmartphoneConfiguration(Color.WHITE, Battery.MAH_3000, Set.of()),
                "Color WHITE is not available for product Iphone 14."),
            arguments(
                new SmartphoneConfiguration(Color.BLACK, Battery.MAH_4000, Set.of()),
                "Battery MAH_4000 is not available for product Iphone 14."),
            arguments(
                new SmartphoneConfiguration(
                    Color.BLACK, Battery.MAH_3000, Set.of(Accessory.CASE, Accessory.CHARGER)),
                "Accessory CHARGER is not available for product Iphone 14."));
    }

    private static Stream<Arguments> incompleteOffers() {
        return Stream.of(
            arguments(Set.of(), Set.of(Battery.MAH_3000), "Allowed colors cannot be empty."),
            arguments(Set.of(Color.BLACK), Set.of(), "Allowed batteries cannot be empty."));
    }

    private static Smartphone createPhone(Set<Color> colors, Set<Battery> batteries, Set<Accessory> accessories) {
        return new Smartphone("Iphone 14", new BigDecimal("4000"), 3, colors, batteries, accessories);
    }
}
