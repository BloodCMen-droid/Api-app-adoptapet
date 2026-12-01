package com.adoptapet.dto.request;

import com.adoptapet.model.enums.TipoMascota;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body para crear / actualizar una mascota. */
public record MascotaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no debe superar 100 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio (PERRO, GATO, CONEJO, AVE, OTRO)")
        TipoMascota tipo,

        String descripcion,

        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 600, message = "La edad no es válida")
        Integer edad
) {
}
