package com.maksio.exception;

public class InvalidConfigurationException extends ShopException {
    private InvalidConfigurationException(String message) {
        super(message);
    }

    public static InvalidConfigurationException wrongType(String productName) {
        return new InvalidConfigurationException("Configuration does not match product " + productName + ".");
    }

    public static InvalidConfigurationException notAllowed(String optionName, Object value, String productName) {
        return new InvalidConfigurationException(
                optionName + " " + value + " is not available for product " + productName + ".");
    }
}
