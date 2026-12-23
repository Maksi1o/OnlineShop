package com.maksio.repository;

import com.maksio.domain.Customer;
import com.maksio.domain.DiscountCode;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.domain.configuration.ProductConfiguration;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryOrderRepositoryTest {
    private final OrderRepository orderRepository = new InMemoryOrderRepository();

    @Test
    void shouldFindOrderWithIdBiggerThanCachedLongs() {
        IntStream.rangeClosed(1, 127).forEach(number -> orderRepository.save(createOrder()));
        Order lastOrder = orderRepository.save(createOrder());

        Optional<Order> order = orderRepository.findById(128L);

        assertThat(order).containsSame(lastOrder);
    }

    @Test
    void shouldNotStoreSameOrderTwice() {
        Order order = orderRepository.save(createOrder());

        assertThatThrownBy(() -> orderRepository.save(order))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Id already assigned.");
        assertThat(orderRepository.findAll()).containsExactly(order);
    }

    @Test
    void shouldNotAddLaterOrdersToReturnedList() {
        Order firstOrder = orderRepository.save(createOrder());
        List<Order> orders = orderRepository.findAll();

        orderRepository.save(createOrder());

        assertThat(orders).containsExactly(firstOrder);
    }

    private static Order createOrder() {
        return new Order(
            new Customer(1L, "Jaro", "jaro@shop.com"),
            List.of(new OrderItem(1L, "Charger", ProductConfiguration.NONE, new BigDecimal("100"), 1)),
            LocalDateTime.of(2026, 12, 22, 11, 0),
            DiscountCode.NONE);
    }
}
