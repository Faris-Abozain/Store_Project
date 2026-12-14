package com.store.exception;

public class InsufficientStockException extends ConflictException {

    public InsufficientStockException(String productName, int requested, int available) {
        super("cannot sell " + requested + " of '" + productName + "', only " + available + " in stock");
    }
}
