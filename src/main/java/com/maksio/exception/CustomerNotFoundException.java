package com.maksio.exception;

public class CustomerNotFoundException extends ShopException {
    public CustomerNotFoundException(Long id) {
        super("Customer with id " + id + " not found.");
    }
}
