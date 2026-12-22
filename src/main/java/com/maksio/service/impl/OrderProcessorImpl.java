package com.maksio.service.impl;

import com.maksio.domain.Customer;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.repository.OrderRepository;
import com.maksio.service.OrderProcessor;
import com.maksio.validator.Validation;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

@RequiredArgsConstructor
public class OrderProcessorImpl implements OrderProcessor {
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final ZoneId INVOICE_ZONE = ZoneId.of("Europe/Warsaw");
    private static final String SUBTOTAL_LABEL = "Subtotal: ";
    private static final String DISCOUNT_LABEL = "Discount: ";
    private static final String INVOICE_LABEL = "INVOICE ";
    private static final String DATE_LABEL = "Date: ";
    private static final String CUSTOMER_LABEL = "Customer: ";
    private static final String TOTAL_LABEL = "TOTAL: ";
    private static final String INVOICE_NUMBER_PREFIX = "FV/";
    private static final String LINE_BREAK = "\n";
    private static final int THREAD_COUNT = 4;

    private final OrderRepository orderRepository;

    @Override
    public String processOrder(Long orderId) {
        Validation.requireNonNullValue(orderId, "Order id");
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markProcessed();
        return buildInvoice(order);
    }

    @Override
    public List<String> processOrders(List<Long> orderIds) {
        Validation.requireNonNullValue(orderIds, "Order ids");
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Future<String>> futures = orderIds.stream()
                .map(orderId -> executor.submit(() -> processOrder(orderId)))
                .toList();
            return futures.stream()
                .map(this::getInvoice)
                .toList();
        } finally {
            executor.shutdown();
        }
    }

    @Override
    public CompletableFuture<String> processOrderAsync(Long orderId) {
        return CompletableFuture.supplyAsync(() -> processOrder(orderId));
    }

    private String getInvoice(Future<String> future) {
        try {
            return future.get();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private String buildInvoice(Order order) {
        StringBuilder invoice = new StringBuilder();
        appendHeader(invoice, order);
        appendCustomer(invoice, order);
        appendItems(invoice, order);
        appendDiscount(invoice, order);
        appendTotal(invoice, order);
        return invoice.toString();
    }

    private void appendHeader(StringBuilder invoice, Order order) {
        ZonedDateTime invoiceTime = toInvoiceTime(order.getCreatedAt());
        invoice.append(INVOICE_LABEL).append(INVOICE_NUMBER_PREFIX).append(invoiceTime.getYear())
            .append("/").append(order.getId()).append(LINE_BREAK);
        invoice.append(DATE_LABEL).append(invoiceTime.format(DATE_FORMAT)).append(LINE_BREAK);
    }

    private ZonedDateTime toInvoiceTime(LocalDateTime createdAt) {
        return createdAt
            .atZone(ZoneOffset.UTC)
            .withZoneSameInstant(INVOICE_ZONE);
    }

    private void appendCustomer(StringBuilder invoice, Order order) {
        Customer customer = order.getCustomer();
        invoice.append(CUSTOMER_LABEL).append(customer.name()).append(" | ")
            .append(customer.email()).append(LINE_BREAK);
    }

    private void appendItems(StringBuilder invoice, Order order) {
        List<OrderItem> items = order.getItems();
        IntStream.rangeClosed(1, items.size())
            .mapToObj(number -> number + ". " + describeItem(items.get(number - 1)))
            .forEach(line -> invoice.append(line).append(LINE_BREAK));
    }

    private void appendDiscount(StringBuilder invoice, Order order) {
        invoice.append(SUBTOTAL_LABEL).append(order.getSubtotalPrice()).append(LINE_BREAK);
        invoice.append(DISCOUNT_LABEL).append(order.getDiscountCode())
            .append(" (-").append(order.getDiscountCode().getPercent()).append("%)")
            .append(LINE_BREAK);
    }

    private void appendTotal(StringBuilder invoice, Order order) {
        invoice.append(TOTAL_LABEL).append(order.getTotalPrice());
    }

    private String describeItem(OrderItem item) {
        return item.productName() + " (" + item.configuration().describe()
            + ") x" + item.quantity() + " = " + item.totalPrice();
    }
}
