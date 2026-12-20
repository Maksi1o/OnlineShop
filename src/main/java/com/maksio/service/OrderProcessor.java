package com.maksio.service;

import java.util.List;

public interface OrderProcessor {
    String processOrder(Long orderId);

    List<String> processOrders(List<Long> orderIds);
}
