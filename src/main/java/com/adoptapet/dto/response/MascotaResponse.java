package com.adoptapet.dto.response;

import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;

import java.time.LocalDateTime;
import java.util.List;

/** Detalle de una mascota con sus imágenes. */
public record MascotaResponse(
        Long id,
        String nombre,
        TipoMascota tipo,
        String descripcion,
        Integer edad,
        EstadoMascota estado,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaActualizacion,
        List<ImagenResponse> imagenes
) {
}
