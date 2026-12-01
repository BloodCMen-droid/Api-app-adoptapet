package com.adoptapet.exception;

import org.springframework.http.HttpStatus;

/** Conflicto: duplicado o recurso no disponible (409) */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
