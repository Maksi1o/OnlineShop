package com.maksio.domain;

import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.exception.InvalidConfigurationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ElectronicsTest {
    @Test
    void shouldThrowWhenElectronicsAreConfigured() {
        Electronics charger = new Electronics("Charger", new BigDecimal("100"), 3);
        ComputerConfiguration configuration = new ComputerConfiguration(Ram.GB_8, Cpu.I3);

        assertThatThrownBy(() -> charger.validateConfiguration(configuration))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage("Configuration does not match product Charger.");
    }
}
