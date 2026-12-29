package com.smartbiz.smartbiz_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Base for every error the API reports on purpose; the message is safe to show to users. */
@Getter
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
