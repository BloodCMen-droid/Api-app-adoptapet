package com.adoptapet.dto.request;

import com.adoptapet.model.enums.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;

/** Body: { "estado": "EN_REVISION" } */
public record EstadoSolicitudRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoSolicitud estado
) {
}
