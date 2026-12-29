package com.smartbiz.smartbiz_backend.exception;

import org.springframework.http.HttpStatus;

/** 404: the requested record does not exist. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource) {
        super(HttpStatus.NOT_FOUND, resource + " not found");
    }
}
