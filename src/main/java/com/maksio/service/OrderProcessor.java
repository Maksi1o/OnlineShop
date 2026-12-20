package com.maksio.service;

import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.OrderProcessingException;
import com.maksio.exception.ValidationException;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Processes placed orders and generates invoices, one by one, concurrently or asynchronously.
 */
public interface OrderProcessor {
    /**
     * Processes order and generates its invoice.
     * Marks order as processed, so each order can be processed only once.
     *
     * @param orderId id of order to process
     * @return invoice as text
     * @throws ValidationException if order id is null
     * @throws OrderNotFoundException if order with given id does not exist
     * @throws OrderProcessingException if order is already processed
     */
    String processOrder(Long orderId);

    /**
     * Processes multiple orders concurrently.
     * If any order fails, exception is thrown and no invoices are returned,
     * but orders processed before failure stay processed.
     *
     * @param orderIds ids of orders to process
     * @return invoices in same order as given ids
     * @throws ValidationException if any order id is null
     * @throws OrderNotFoundException if any order does not exist
     * @throws OrderProcessingException if any order is already processed
     */
    List<String> processOrders(List<Long> orderIds);

    /**
     * Processes order asynchronously.
     * Returns immediately, invoice is generated in background.
     *
     * @param orderId id of order to process
     * @return future with invoice; completes exceptionally with same exceptions as processOrder
     */
    CompletableFuture<String> processOrderAsync(Long orderId);
}
