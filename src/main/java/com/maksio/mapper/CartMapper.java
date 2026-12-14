package com.maksio.mapper;

import com.maksio.domain.Cart;
import com.maksio.domain.CartItem;
import com.maksio.dto.CartDto;
import com.maksio.dto.CartItemDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CartMapper {
    public static CartDto toDto(Cart cart) {
        Objects.requireNonNull(cart, "Cart cannot be null.");
        return new CartDto(
            cart.getCustomerId(),
            cart.getItems().stream()
                .map(CartMapper::toItemDto)
                .toList(),
            cart.getTotalPrice()
        );
    }

    public static CartItemDto toItemDto(CartItem item) {
        Objects.requireNonNull(item, "Cart item cannot be null.");
        return new CartItemDto(
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getConfiguration(),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getTotalPrice()
        );
    }
}
