package com.adoptapet.exception;

import org.springframework.http.HttpStatus;

/** No autorizado (401). Sin uso mientras el backend no tenga seguridad; se conserva para el futuro. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
