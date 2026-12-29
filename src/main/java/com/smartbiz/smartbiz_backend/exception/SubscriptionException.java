package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 403: the business's subscription does not allow this action. */
public class SubscriptionException extends ApiException {

    public SubscriptionException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
