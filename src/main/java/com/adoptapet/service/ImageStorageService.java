package com.adoptapet.service;

import org.springframework.web.multipart.MultipartFile;

/** Almacenamiento externo de imágenes (implementado con Cloudinary). */
public interface ImageStorageService {

    record StoredImage(String url, String publicId) {
    }

    StoredImage subir(MultipartFile archivo);

    void eliminar(String publicId);
}
