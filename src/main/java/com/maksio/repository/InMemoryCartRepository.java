package com.maksio.repository;

import com.maksio.domain.Cart;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryCartRepository implements CartRepository {
    private final Map<Long, Cart> carts = new HashMap<>();

    @Override
    public Cart save(Cart cart) {
        carts.put(cart.getCustomerId(), cart);
        return cart;
    }

    @Override
    public Optional<Cart> findByCustomerId(Long customerId) {
        return Optional.ofNullable(carts.get(customerId));
    }
}
