package com.maksio.repository;

import com.maksio.domain.Cart;

import java.util.Optional;

public interface CartRepository {
    Cart save(Cart cart);

    Optional<Cart> findByCustomerId(Long customerId);
}
