package com.adoptapet.service;

import com.adoptapet.dto.request.MascotaRequest;
import com.adoptapet.dto.response.MascotaResponse;
import com.adoptapet.dto.response.MascotaResumenResponse;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;

public interface MascotaService {

    PageResponse<MascotaResumenResponse> listarCatalogo(TipoMascota tipo, EstadoMascota estado, String q,
                                                        int page, int size);

    MascotaResponse obtenerDetalle(Long id, boolean esAdmin);

    MascotaResponse crear(MascotaRequest request);

    MascotaResponse actualizar(Long id, MascotaRequest request);

    MascotaResponse cambiarEstado(Long id, EstadoMascota estado);

    /** Soft-delete: pasa la mascota a DESACTIVADA (nunca se elimina físicamente). */
    void desactivar(Long id);

    Mascota buscarEntidad(Long id);
}
