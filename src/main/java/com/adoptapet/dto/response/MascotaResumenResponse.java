package com.adoptapet.dto.response;

import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;

/** Elemento del listado paginado del catálogo. */
public record MascotaResumenResponse(
        Long id,
        String nombre,
        TipoMascota tipo,
        Integer edad,
        EstadoMascota estado,
        String imagenPrincipalUrl
) {
}
