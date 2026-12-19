package com.maksio.service;

import com.maksio.domain.DiscountCode;
import com.maksio.dto.OrderDto;

public interface OrderService {
    OrderDto placeOrder(Long customerId, DiscountCode discountCode);

    OrderDto getOrderById(Long orderId);
}
