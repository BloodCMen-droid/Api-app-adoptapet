package com.adoptapet.controller;

import com.adoptapet.dto.request.OrdenImagenesRequest;
import com.adoptapet.dto.response.ImagenResponse;
import com.adoptapet.service.MascotaImagenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/mascotas/{id}/imagenes")
@Tag(name = "Admin · Imágenes de mascotas", description = "Cloudinary (sin autenticación en el backend)")
public class AdminMascotaImagenController {

    private final MascotaImagenService imagenService;

    public AdminMascotaImagenController(MascotaImagenService imagenService) {
        this.imagenService = imagenService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir imagen (multipart, campo 'archivo') → Cloudinary + BD")
    public ResponseEntity<ImagenResponse> subir(@PathVariable Long id,
                                                @RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imagenService.subir(id, archivo));
    }

    @PutMapping("/{imgId}/principal")
    @Operation(summary = "Marcar imagen como principal (queda exactamente una)")
    public ResponseEntity<List<ImagenResponse>> marcarPrincipal(@PathVariable Long id, @PathVariable Long imgId) {
        return ResponseEntity.ok(imagenService.marcarPrincipal(id, imgId));
    }

    @PutMapping("/orden")
    @Operation(summary = "Reordenar: enviar todos los IDs de imágenes en el nuevo orden")
    public ResponseEntity<List<ImagenResponse>> reordenar(@PathVariable Long id,
                                                          @Valid @RequestBody OrdenImagenesRequest request) {
        return ResponseEntity.ok(imagenService.reordenar(id, request.imagenIds()));
    }

    @DeleteMapping("/{imgId}")
    @Operation(summary = "Borra la imagen de la BD y de Cloudinary (public_id)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @PathVariable Long imgId) {
        imagenService.eliminar(id, imgId);
        return ResponseEntity.noContent().build();
    }
}
