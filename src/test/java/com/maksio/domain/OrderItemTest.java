package com.maksio.domain;

import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OrderItemTest {
    @Test
    void shouldKeepPriceWithSurchargeFromMomentOfOrdering() {
        Computer computer =
            new Computer("Office PC", new BigDecimal("2500"), 3, Set.of(Ram.GB_16), Set.of(Cpu.I5));
        computer.assignId(7L);
        ComputerConfiguration configuration = new ComputerConfiguration(Ram.GB_16, Cpu.I5);
        OrderItem orderItem = OrderItem.from(new CartItem(computer, configuration, 2));

        computer.update(new BigDecimal("9999"), 3);

        assertThat(orderItem)
            .isEqualTo(new OrderItem(7L, "Office PC", configuration, new BigDecimal("3000.00"), 2));
        assertThat(orderItem.totalPrice()).isEqualByComparingTo("6000.00");
    }
}
