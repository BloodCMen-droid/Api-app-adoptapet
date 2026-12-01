package com.adoptapet.controller;

import com.adoptapet.dto.response.FavoritoResponse;
import com.adoptapet.util.FirebaseUidHeader;
import com.adoptapet.service.FavoritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favoritos")
@Tag(name = "Favoritos", description = "Requiere el encabezado X-Firebase-Uid")
public class FavoritoController {

    private final FavoritoService favoritoService;

    public FavoritoController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    @GetMapping
    @Operation(summary = "Lista de favoritos del usuario (con el estado actual de cada mascota)")
    public ResponseEntity<List<FavoritoResponse>> listar(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid) {
        return ResponseEntity.ok(favoritoService.listar(FirebaseUidHeader.validar(firebaseUid)));
    }

    @PostMapping("/{mascotaId}")
    @Operation(summary = "Agregar a favoritos (409 si ya existe)")
    public ResponseEntity<FavoritoResponse> agregar(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid,
                                                    @PathVariable Long mascotaId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoritoService.agregar(FirebaseUidHeader.validar(firebaseUid), mascotaId));
    }

    @DeleteMapping("/{mascotaId}")
    @Operation(summary = "Quitar de favoritos")
    public ResponseEntity<Void> quitar(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid,
                                       @PathVariable Long mascotaId) {
        favoritoService.quitar(FirebaseUidHeader.validar(firebaseUid), mascotaId);
        return ResponseEntity.noContent().build();
    }
}
