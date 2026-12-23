package com.maksio.domain;

import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ComputerTest {
    private static final BigDecimal PRICE = new BigDecimal("2500");

    private final Computer computer = new Computer(
        "Office PC", PRICE, 3, Set.of(Ram.GB_8, Ram.GB_16), Set.of(Cpu.I3, Cpu.I5));

    @Test
    void shouldThrowWhenRamIsNotAllowed() {
        ComputerConfiguration configuration = new ComputerConfiguration(Ram.GB_32, Cpu.I5);

        assertThatThrownBy(() -> computer.validateConfiguration(configuration))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage("RAM GB_32 is not available for product Office PC.");
    }

    @Test
    void shouldThrowWhenCpuIsNotAllowed() {
        ComputerConfiguration configuration = new ComputerConfiguration(Ram.GB_16, Cpu.I9);

        assertThatThrownBy(() -> computer.validateConfiguration(configuration))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage("CPU I9 is not available for product Office PC.");
    }

    @Test
    void shouldThrowWhenConfigurationIsForAnotherProductType() {
        assertThatThrownBy(() -> computer.validateConfiguration(ProductConfiguration.NONE))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage("Configuration does not match product Office PC.");
    }

    @Test
    void shouldThrowWhenNoRamIsOffered() {
        assertThatThrownBy(() -> new Computer("Office PC", PRICE, 3, Set.of(), Set.of(Cpu.I3)))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Allowed RAMs cannot be empty.");
    }

    @Test
    void shouldThrowWhenNoCpuIsOffered() {
        assertThatThrownBy(() -> new Computer("Office PC", PRICE, 3, Set.of(Ram.GB_8), Set.of()))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Allowed CPUs cannot be empty.");
    }

    @Test
    void shouldListOptionsFromCheapestToMostExpensive() {
        Computer customPc = new Computer(
            "Custom PC", PRICE, 3, Set.of(Ram.values()), Set.of(Cpu.values()));

        Map<String, List<String>> options = customPc.getAllowedOptions();

        assertThat(options).containsOnlyKeys("RAM", "CPU");
        assertThat(options.get("RAM")).containsExactly("GB_8", "GB_16", "GB_32");
        assertThat(options.get("CPU"))
            .containsExactly("I3", "RYZEN_5", "I5", "RYZEN_7", "I7", "RYZEN_9", "I9");
    }

    @Test
    void shouldKeepOfferWhenGivenSetsChangeLater() {
        Set<Ram> rams = EnumSet.of(Ram.GB_8);
        Set<Cpu> cpus = EnumSet.of(Cpu.I3);
        Computer basicPc = new Computer("Basic PC", PRICE, 3, rams, cpus);

        rams.add(Ram.GB_32);
        cpus.add(Cpu.I9);

        assertThat(basicPc.getAllowedRams()).containsExactly(Ram.GB_8);
        assertThat(basicPc.getAllowedCpus()).containsExactly(Cpu.I3);
    }
}
