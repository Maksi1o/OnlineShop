package com.maksio.service;

import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;

public interface CartService {
    CartDto addToCart(Long customerId, AddToCartRequest request);

    CartDto removeFromCart(Long customerId, int itemIndex);

    CartDto getCart(Long customerId);
}
