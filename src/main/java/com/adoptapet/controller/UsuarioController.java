package com.adoptapet.controller;

import com.adoptapet.dto.response.UsuarioResponse;
import com.adoptapet.util.FirebaseUidHeader;
import com.adoptapet.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Sincronización del usuario de Firebase (UID en el encabezado X-Firebase-Uid)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/sync")
    @Operation(summary = "Crea el registro del usuario si no existe (UID del encabezado). 201 si se creó, 200 si ya existía")
    public ResponseEntity<UsuarioResponse> sincronizar(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid) {
        UsuarioService.SyncResult resultado = usuarioService.sincronizar(FirebaseUidHeader.validar(firebaseUid));
        HttpStatus status = resultado.creado() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(resultado.usuario());
    }

    @GetMapping("/me")
    @Operation(summary = "Devuelve id + firebaseUid del usuario indicado en el encabezado")
    public ResponseEntity<UsuarioResponse> me(@RequestHeader(FirebaseUidHeader.NOMBRE) String firebaseUid) {
        return ResponseEntity.ok(usuarioService.obtenerActual(FirebaseUidHeader.validar(firebaseUid)));
    }
}
