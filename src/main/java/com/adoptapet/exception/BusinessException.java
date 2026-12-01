package com.adoptapet.exception;

import org.springframework.http.HttpStatus;

/** Validación o regla de negocio incumplida (400) */
public class BusinessException extends ApiException {

    public BusinessException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
