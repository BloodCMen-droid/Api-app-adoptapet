package com.adoptapet.service;

import com.adoptapet.dto.request.SolicitudRequest;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.model.enums.EstadoSolicitud;

import java.util.List;

public interface SolicitudService {

    SolicitudResponse crear(String firebaseUid, SolicitudRequest request);

    List<SolicitudResponse> listarMias(String firebaseUid);

    SolicitudResponse obtenerMia(String firebaseUid, Long id);

    PageResponse<SolicitudResponse> listarAdmin(EstadoSolicitud estado, Long mascotaId, int page, int size);

    SolicitudResponse obtenerAdmin(Long id);

    SolicitudResponse cambiarEstado(Long id, EstadoSolicitud estado);
}
