package com.adoptapet.service;

import com.adoptapet.dto.response.ImagenResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MascotaImagenService {

    ImagenResponse subir(Long mascotaId, MultipartFile archivo);

    List<ImagenResponse> marcarPrincipal(Long mascotaId, Long imagenId);

    List<ImagenResponse> reordenar(Long mascotaId, List<Long> imagenIds);

    void eliminar(Long mascotaId, Long imagenId);
}
