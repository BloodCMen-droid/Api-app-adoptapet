package com.adoptapet.exception;

import org.springframework.http.HttpStatus;

/** Error al comunicarse con el servicio de imágenes (Cloudinary). */
public class ImageStorageException extends ApiException {

    public ImageStorageException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }

    public ImageStorageException(String message, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, message, cause);
    }
}
