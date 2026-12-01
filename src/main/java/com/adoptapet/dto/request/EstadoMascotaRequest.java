package com.adoptapet.dto.request;

import com.adoptapet.model.enums.EstadoMascota;
import jakarta.validation.constraints.NotNull;

/** Body: { "estado": "EN_PROCESO" } */
public record EstadoMascotaRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoMascota estado
) {
}
