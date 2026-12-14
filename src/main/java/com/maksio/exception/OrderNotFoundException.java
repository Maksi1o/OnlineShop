package com.maksio.exception;

public class OrderNotFoundException extends ShopException {
    public OrderNotFoundException(Long id) {
        super("Order with id " + id + " not found.");
    }
}
