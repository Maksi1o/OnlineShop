package com.maksio.service.impl;

import com.maksio.domain.Cart;
import com.maksio.domain.Product;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.mapper.CartMapper;
import com.maksio.repository.CartRepository;
import com.maksio.repository.ProductRepository;
import com.maksio.service.CartService;
import com.maksio.validator.Validation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    public CartDto addToCart(Long customerId, AddToCartRequest request) {
        Validation.requireNonNullValue(request, "Add to cart request");
        Cart cart = findOrCreateCart(customerId);
        Product product = requireProduct(request.productId());
        cart.addItem(product, request.configuration(), request.quantity());
        return CartMapper.toDto(cartRepository.save(cart));
    }

    @Override
    public CartDto removeFromCart(Long customerId, int itemIndex) {
        Cart cart = findOrCreateCart(customerId);
        cart.removeItem(itemIndex);
        return CartMapper.toDto(cartRepository.save(cart));
    }

    @Override
    public CartDto getCart(Long customerId) {
        return CartMapper.toDto(findOrCreateCart(customerId));
    }

    private Cart findOrCreateCart(Long customerId) {
        Validation.requireNonNullValue(customerId, "Customer id");
        return cartRepository.findByCustomerId(customerId)
            .orElseGet(() -> new Cart(customerId));
    }

    private Product requireProduct(Long productId) {
        Validation.requireNonNullValue(productId, "Product id");
        return productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
