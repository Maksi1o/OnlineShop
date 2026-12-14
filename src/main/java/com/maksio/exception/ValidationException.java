package com.maksio.exception;

public class ValidationException extends ShopException {
    public ValidationException(String fieldName, String reason) {
        super(fieldName + " " + reason + ".");
    }
}
