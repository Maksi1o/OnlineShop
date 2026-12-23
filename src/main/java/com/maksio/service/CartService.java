package com.maksio.service;

import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;

/**
 * Manages customers carts: adding, removing and viewing items.
 */
public interface CartService {
    /**
     * Adds product to customer's cart.
     *
     * @param customerId id of cart owner
     * @param request    product id, chosen configuration and quantity
     * @return updated cart
     * @throws ValidationException           if any argument is null or quantity is not positive
     * @throws ProductNotFoundException      if product with given id does not exist
     * @throws InvalidConfigurationException if configuration is not allowed for product
     * @throws InsufficientStockException    if not enough items in stock
     */
    CartDto addToCart(Long customerId, AddToCartRequest request);

    /**
     * Removes item from customer's cart.
     *
     * @param customerId id of cart owner
     * @param itemIndex  position of item in cart, counted from 0
     * @return updated cart
     * @throws ValidationException if customer id is null or item index is out of range
     */
    CartDto removeFromCart(Long customerId, int itemIndex);

    /**
     * Returns customer's cart.
     *
     * @param customerId id of cart owner
     * @return customer's cart, empty if customer has not added anything yet
     * @throws ValidationException if customer id is null
     */
    CartDto getCart(Long customerId);
}
