package com.yoevent.event_service.infrastructure.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends com.yoevent.event_service.application.exception.ResourceNotFoundException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}