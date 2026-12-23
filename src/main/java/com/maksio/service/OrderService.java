package com.maksio.service;

import com.maksio.domain.DiscountCode;
import com.maksio.dto.OrderDto;
import com.maksio.exception.CustomerNotFoundException;
import com.maksio.exception.EmptyCartException;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;

/**
 * Places orders from customers carts and gives access to placed orders.
 */
public interface OrderService {
    /**
     * Places order from customer's cart.
     * Decreases stock of ordered products and clears cart.
     *
     * @param customerId   id of customer placing order
     * @param discountCode discount code, NONE if customer has no code
     * @return placed order with assigned id
     * @throws ValidationException        if any argument is null
     * @throws CustomerNotFoundException  if customer with given id does not exist
     * @throws EmptyCartException         if customer's cart is empty
     * @throws ProductNotFoundException   if product from cart no longer exists
     * @throws InsufficientStockException if not enough items in stock
     */
    OrderDto placeOrder(Long customerId, DiscountCode discountCode);

    /**
     * Returns order with given id.
     *
     * @param orderId id of order to find
     * @return found order
     * @throws ValidationException    if order id is null
     * @throws OrderNotFoundException if order with given id does not exist
     */
    OrderDto getOrderById(Long orderId);
}
