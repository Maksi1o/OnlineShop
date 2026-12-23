package com.maksio.repository;

import com.maksio.domain.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private long idCounter = 1L;

    @Override
    public synchronized Order save(Order order) {
        order.assignId(idCounter);
        orders.add(order);
        idCounter++;
        return order;
    }

    @Override
    public synchronized Optional<Order> findById(Long id) {
        return orders.stream()
            .filter(order -> Objects.equals(order.getId(), id))
            .findFirst();
    }

    @Override
    public synchronized List<Order> findAll() {
        return List.copyOf(orders);
    }
}
