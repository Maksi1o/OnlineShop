package com.maksio.service;

import com.maksio.dto.OrderDto;

public interface OrderService {
    OrderDto placeOrder(Long customerId);

    OrderDto getOrderById(Long orderId);
}
