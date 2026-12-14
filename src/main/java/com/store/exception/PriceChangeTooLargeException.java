package com.store.exception;

public class PriceChangeTooLargeException extends ConflictException {

    public PriceChangeTooLargeException(int oldPrice, int newPrice) {
        super("price change from " + oldPrice + " to " + newPrice + " exceeds 50% limit");
    }
}
