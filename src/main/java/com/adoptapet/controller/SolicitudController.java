package com.adoptapet.controller;

import com.adoptapet.dto.request.SolicitudRequest;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.util.FirebaseUidHeader;
import com.adoptapet.service.SolicitudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/solicitudes")
@Tag(name = "Solicitudes de adopción", description = "Requiere el encabezado X-Firebase-Uid. El UID nunca se toma del body")
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @PostMapping
    @Operation(summary = "Crear solicitud (409 si la mascota está ADOPTADA o DESACTIVADA)")
    public ResponseEntity<SolicitudResponse> crear(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid,
                                                   @Valid @RequestBody SolicitudRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(solicitudService.crear(FirebaseUidHeader.validar(firebaseUid), request));
    }

    @GetMapping
    @Operation(summary = "Mis solicitudes")
    public ResponseEntity<List<SolicitudResponse>> misSolicitudes(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid) {
        return ResponseEntity.ok(solicitudService.listarMias(FirebaseUidHeader.validar(firebaseUid)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una de mis solicitudes (403 si no es mía)")
    public ResponseEntity<SolicitudResponse> detalle(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid,
                                                     @PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.obtenerMia(FirebaseUidHeader.validar(firebaseUid), id));
    }
}
