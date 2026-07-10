package com.yoevent.event_service.infrastructure.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends com.yoevent.event_service.application.exception.BadRequestException {
    public BadRequestException(String message) {
        super(message);
    }
}