package com.maksio.dto;

import com.maksio.domain.Computer;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;

import java.math.BigDecimal;
import java.util.Set;

public record CreateComputerRequest(
    String name,
    BigDecimal price,
    int availableQuantity,
    Set<Ram> allowedRams,
    Set<Cpu> allowedCpus
) implements CreateProductRequest {
    @Override
    public Computer toProduct() {
        return new Computer(name, price, availableQuantity, allowedRams, allowedCpus);
    }
}
