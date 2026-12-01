package com.adoptapet.exception;

import org.springframework.http.HttpStatus;

/** Operación no permitida sobre un recurso ajeno, p. ej. una solicitud de otro usuario (403) */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
