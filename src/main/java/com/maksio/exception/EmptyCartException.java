package com.maksio.exception;

public class EmptyCartException extends ShopException {
    public EmptyCartException() {
        super("Cart is empty.");
    }
}
