package com.adoptapet.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body para crear una solicitud de adopción.
 * El firebase_uid NO se recibe aquí: se toma del encabezado X-Firebase-Uid.
 */
public record SolicitudRequest(
        @NotNull(message = "El mascotaId es obligatorio")
        Long mascotaId,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100)
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100)
        String apellidos,

        @NotBlank(message = "El DNI es obligatorio")
        @Size(max = 15, message = "El DNI no debe superar 15 caracteres")
        String dni,

        @NotNull(message = "La edad es obligatoria")
        @Min(value = 1, message = "La edad no es válida")
        @Max(value = 120, message = "La edad no es válida")
        Integer edad,

        @Size(max = 30)
        String estadoCivil,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20)
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150)
        String correo,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 255)
        String direccion,

        String motivoAdopcion
) {
}
