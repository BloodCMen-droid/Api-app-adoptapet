package com.adoptapet.dto.response;

import com.adoptapet.model.enums.EstadoSolicitud;

import java.time.LocalDateTime;

public record SolicitudResponse(
        Long id,
        String firebaseUid,
        Long mascotaId,
        String mascotaNombre,
        String nombres,
        String apellidos,
        String dni,
        Integer edad,
        String estadoCivil,
        String telefono,
        String correo,
        String direccion,
        String motivoAdopcion,
        EstadoSolicitud estado,
        LocalDateTime fechaSolicitud,
        LocalDateTime fechaActualizacion
) {
}
