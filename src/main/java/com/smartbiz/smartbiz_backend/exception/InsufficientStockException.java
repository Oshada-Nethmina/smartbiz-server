package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 409: a sale asks for more items than are in stock. */
public class InsufficientStockException extends ApiException {

    public InsufficientStockException(String productName, int available) {
        super(HttpStatus.CONFLICT, "Not enough stock for product: " + productName + " (" + available + " left)");
    }
}
