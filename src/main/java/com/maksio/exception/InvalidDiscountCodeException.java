package com.maksio.exception;

public class InvalidDiscountCodeException extends ShopException {
    public InvalidDiscountCodeException(String code) {
        super("Discount code " + code + " is invalid.");
    }
}
