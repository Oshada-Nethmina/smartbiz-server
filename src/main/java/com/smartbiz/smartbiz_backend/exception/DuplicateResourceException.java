package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 409: a record with the same unique value already exists. */
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
