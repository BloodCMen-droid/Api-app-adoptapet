package com.adoptapet.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Body: { "imagenIds": [3, 1, 2] } — IDs en el orden de visualización deseado. */
public record OrdenImagenesRequest(
        @NotEmpty(message = "Debe enviar la lista de IDs de imágenes")
        List<Long> imagenIds
) {
}
