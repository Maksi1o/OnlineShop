package com.maksio.repository;

import com.maksio.domain.Cart;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryCartRepositoryTest {
    private final CartRepository cartRepository = new InMemoryCartRepository();

    @Test
    void shouldReplaceOnlyCartOfSameCustomer() {
        Cart otherCustomerCart = cartRepository.save(new Cart(2L));
        cartRepository.save(new Cart(1L));
        Cart newCart = new Cart(1L);

        cartRepository.save(newCart);

        assertThat(cartRepository.findByCustomerId(1L)).containsSame(newCart);
        assertThat(cartRepository.findByCustomerId(2L)).containsSame(otherCustomerCart);
    }
}
