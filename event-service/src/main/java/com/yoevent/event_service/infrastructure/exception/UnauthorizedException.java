package com.yoevent.event_service.infrastructure.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnauthorizedException extends com.yoevent.event_service.application.exception.UnauthorizedException {
    public UnauthorizedException(String message) {
        super(message);
    }
}