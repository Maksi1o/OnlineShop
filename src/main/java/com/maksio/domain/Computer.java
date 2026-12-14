package com.maksio.domain;

import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.validator.Validation;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
public final class Computer extends Product {
    private static final String RAM_OPTION = "RAM";
    private static final String CPU_OPTION = "CPU";

    private final Set<Ram> allowedRams;
    private final Set<Cpu> allowedCpus;

    public Computer(String name, BigDecimal price, int availableQuantity, Set<Ram> allowedRams, Set<Cpu> allowedCpus) {
        super(name, price, availableQuantity);
        this.allowedRams = Set.copyOf(Validation.requireNotEmpty(allowedRams, "Allowed RAMs"));
        this.allowedCpus = Set.copyOf(Validation.requireNotEmpty(allowedCpus, "Allowed CPUs"));
    }

    @Override
    public ProductType getType() {
        return ProductType.COMPUTER;
    }

    @Override
    public Map<String, List<String>> getAllowedOptions() {
        return Map.of(RAM_OPTION, sortedNames(allowedRams), CPU_OPTION, sortedNames(allowedCpus));
    }

    @Override
    public void validateConfiguration(ProductConfiguration configuration) {
        ComputerConfiguration computerConfiguration =
                requireConfigurationType(configuration, ComputerConfiguration.class);
        requireAllowed(allowedRams, computerConfiguration.ram(), RAM_OPTION);
        requireAllowed(allowedCpus, computerConfiguration.cpu(), CPU_OPTION);
    }
}
