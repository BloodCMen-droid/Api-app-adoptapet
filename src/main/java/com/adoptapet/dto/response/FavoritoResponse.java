package com.adoptapet.dto.response;

import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;

import java.time.LocalDateTime;

/** Favorito del usuario con el estado ACTUAL de la mascota. */
public record FavoritoResponse(
        Long mascotaId,
        String nombre,
        TipoMascota tipo,
        EstadoMascota estado,
        String imagenPrincipalUrl,
        LocalDateTime fechaRegistro
) {
}
