package com.adoptapet.controller;

import com.adoptapet.dto.request.EstadoMascotaRequest;
import com.adoptapet.dto.request.MascotaRequest;
import com.adoptapet.dto.response.MascotaResponse;
import com.adoptapet.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/mascotas")
@Tag(name = "Admin · Mascotas", description = "Administración (sin autenticación en el backend)")
public class AdminMascotaController {

    private final MascotaService mascotaService;

    public AdminMascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @PostMapping
    @Operation(summary = "Crear mascota (queda DISPONIBLE)")
    public ResponseEntity<MascotaResponse> crear(@Valid @RequestBody MascotaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mascotaService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de la mascota")
    public ResponseEntity<MascotaResponse> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody MascotaRequest request) {
        return ResponseEntity.ok(mascotaService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado: DISPONIBLE, EN_PROCESO, ADOPTADA, DESACTIVADA")
    public ResponseEntity<MascotaResponse> cambiarEstado(@PathVariable Long id,
                                                         @Valid @RequestBody EstadoMascotaRequest request) {
        return ResponseEntity.ok(mascotaService.cambiarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete: la mascota pasa a DESACTIVADA")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        mascotaService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
