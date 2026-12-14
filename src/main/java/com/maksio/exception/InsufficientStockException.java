package com.maksio.exception;

public class InsufficientStockException extends ShopException {
    public InsufficientStockException(String productName, int requestedQuantity, int availableQuantity) {
        super("Not enough stock for product " + productName + ": requested " + requestedQuantity
                + ", available " + availableQuantity + ".");
    }
}
