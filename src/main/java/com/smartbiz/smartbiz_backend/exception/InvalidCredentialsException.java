package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 401: wrong email or password. */
public class InvalidCredentialsException extends ApiException {

    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
}
