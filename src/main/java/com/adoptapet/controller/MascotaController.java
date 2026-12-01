package com.adoptapet.controller;

import com.adoptapet.dto.response.MascotaResponse;
import com.adoptapet.dto.response.MascotaResumenResponse;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import com.adoptapet.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mascotas")
@Tag(name = "Mascotas (catálogo público)", description = "Sin autenticación")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping
    @Operation(summary = "Listado paginado. Filtros opcionales: tipo, estado, q (texto en nombre/descripción)")
    public ResponseEntity<PageResponse<MascotaResumenResponse>> listar(
            @RequestParam(required = false) TipoMascota tipo,
            @RequestParam(required = false) EstadoMascota estado,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(mascotaService.listarCatalogo(tipo, estado, q, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una mascota con sus imágenes")
    public ResponseEntity<MascotaResponse> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(mascotaService.obtenerDetalle(id, false));
    }
}
