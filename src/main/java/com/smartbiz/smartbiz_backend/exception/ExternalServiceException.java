package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 502: a service we depend on, such as OpenAI, failed. */
public class ExternalServiceException extends ApiException {

    public ExternalServiceException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
