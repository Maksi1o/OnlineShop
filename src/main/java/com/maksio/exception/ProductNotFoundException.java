package com.maksio.exception;

public class ProductNotFoundException extends ShopException {
    public ProductNotFoundException(Long id) {
        super("Product with id " + id + " not found.");
    }
}
