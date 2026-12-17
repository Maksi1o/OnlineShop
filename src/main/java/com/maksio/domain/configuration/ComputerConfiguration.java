package com.maksio.domain.configuration;

import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.validator.Validation;

import java.math.BigDecimal;

public record ComputerConfiguration(Ram ram, Cpu cpu) implements ProductConfiguration {
    public ComputerConfiguration {
        Validation.requireNonNullValue(ram, "RAM");
        Validation.requireNonNullValue(cpu, "CPU");
    }

    @Override
    public BigDecimal surcharge() {
        return ram.getSurcharge().add(cpu.getSurcharge());
    }

    @Override
    public String describe() {
        return ram + " / " + cpu;
    }
}
