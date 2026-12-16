package com.maksio.service.impl;

import com.maksio.domain.Customer;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.repository.OrderRepository;
import com.maksio.service.OrderProcessor;
import com.maksio.validator.Validation;
import lombok.RequiredArgsConstructor;

import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
public class OrderProcessorImpl implements OrderProcessor {
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String INVOICE_LABEL = "INVOICE ";
    private static final String INVOICE_NUMBER_PREFIX = "FV/";
    private static final String DATE_LABEL = "Date: ";
    private static final String CUSTOMER_LABEL = "Customer: ";
    private static final String TOTAL_LABEL = "TOTAL: ";
    private static final String LINE_BREAK = "\n";

    private final OrderRepository orderRepository;

    @Override
    public String processOrder(Long orderId) {
        Validation.requireNonNullValue(orderId, "Order Id");
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markProcessed();
        return buildInvoice(order);
    }

    private String buildInvoice(Order order) {
        StringBuilder invoice = new StringBuilder();
        invoice.append(INVOICE_LABEL).append(INVOICE_NUMBER_PREFIX).append(order.getCreatedAt().getYear())
            .append("/").append(order.getId()).append(LINE_BREAK);

        invoice.append(DATE_LABEL).append(order.getCreatedAt().format(DATE_FORMAT)).append(LINE_BREAK);

        Customer customer = order.getCustomer();
        invoice.append(CUSTOMER_LABEL).append(customer.name()).append(" | ")
            .append(customer.email()).append(LINE_BREAK);

        int counter = 1;
        for (OrderItem item : order.getItems()) {
            invoice.append(counter).append(". ").append(item.productName()).append(" x")
                .append(item.quantity()).append(" = ").append(item.totalPrice()).append(LINE_BREAK);
            counter++;
        }

        invoice.append(TOTAL_LABEL).append(order.getTotalPrice());
        return invoice.toString();
    }
}
