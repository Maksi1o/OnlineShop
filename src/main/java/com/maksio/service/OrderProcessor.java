package com.maksio.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface OrderProcessor {
    String processOrder(Long orderId);

    List<String> processOrders(List<Long> orderIds);

    CompletableFuture<String> processOrderAsync(Long orderId);
}
