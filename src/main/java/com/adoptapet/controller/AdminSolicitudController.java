package com.adoptapet.controller;

import com.adoptapet.dto.request.EstadoSolicitudRequest;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.model.enums.EstadoSolicitud;
import com.adoptapet.service.SolicitudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/solicitudes")
@Tag(name = "Admin · Solicitudes", description = "Administración (sin autenticación en el backend)")
public class AdminSolicitudController {

    private final SolicitudService solicitudService;

    public AdminSolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @GetMapping
    @Operation(summary = "Todas las solicitudes, paginadas. Filtros opcionales: estado, mascotaId")
    public ResponseEntity<PageResponse<SolicitudResponse>> listar(
            @RequestParam(required = false) EstadoSolicitud estado,
            @RequestParam(required = false) Long mascotaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(solicitudService.listarAdmin(estado, mascotaId, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle completo de una solicitud")
    public ResponseEntity<SolicitudResponse> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.obtenerAdmin(id));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado: ENVIADA, EN_REVISION, APROBADA (mascota → ADOPTADA), RECHAZADA")
    public ResponseEntity<SolicitudResponse> cambiarEstado(@PathVariable Long id,
                                                           @Valid @RequestBody EstadoSolicitudRequest request) {
        return ResponseEntity.ok(solicitudService.cambiarEstado(id, request.estado()));
    }
}
