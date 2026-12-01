package com.adoptapet.controller;

import com.adoptapet.dto.response.RefugioResponse;
import com.adoptapet.service.RefugioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/refugio")
@Tag(name = "Refugio", description = "Público")
public class RefugioController {

    private final RefugioService refugioService;

    public RefugioController(RefugioService refugioService) {
        this.refugioService = refugioService;
    }

    @GetMapping
    @Operation(summary = "Devuelve el único registro de ubicación del refugio")
    public ResponseEntity<RefugioResponse> obtener() {
        return ResponseEntity.ok(refugioService.obtener());
    }
}
