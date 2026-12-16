package com.maksio.exception;

public class OrderProcessingException extends ShopException {
    public OrderProcessingException(Long orderId, String reason) {
        super("Order with id " + orderId + " " + reason + ".");
    }
}
