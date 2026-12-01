package com.adoptapet.service.impl;

import com.adoptapet.exception.ImageStorageException;
import com.adoptapet.service.ImageStorageService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryImageStorageService implements ImageStorageService {

    private final Cloudinary cloudinary;
    private final String cloudName;
    private final String carpeta;

    public CloudinaryImageStorageService(Cloudinary cloudinary,
                                         @Value("${cloudinary.cloud-name:}") String cloudName,
                                         @Value("${cloudinary.folder:adoptapet/mascotas}") String carpeta) {
        this.cloudinary = cloudinary;
        this.cloudName = cloudName;
        this.carpeta = carpeta;
    }

    @Override
    public StoredImage subir(MultipartFile archivo) {
        verificarConfiguracion();
        try {
            Map<?, ?> resultado = cloudinary.uploader().upload(archivo.getBytes(),
                    ObjectUtils.asMap("folder", carpeta, "resource_type", "image"));
            String url = (String) resultado.get("secure_url");
            String publicId = (String) resultado.get("public_id");
            if (url == null || publicId == null) {
                throw new ImageStorageException("Cloudinary no devolvió la URL o el public_id de la imagen");
            }
            return new StoredImage(url, publicId);
        } catch (IOException | RuntimeException e) {
            if (e instanceof ImageStorageException ise) {
                throw ise;
            }
            throw new ImageStorageException("No se pudo subir la imagen a Cloudinary", e);
        }
    }

    @Override
    public void eliminar(String publicId) {
        verificarConfiguracion();
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException e) {
            throw new ImageStorageException("No se pudo eliminar la imagen en Cloudinary", e);
        }
    }

    private void verificarConfiguracion() {
        if (cloudName == null || cloudName.isBlank()) {
            throw new ImageStorageException("Cloudinary no está configurado (cloudinary.cloud-name vacío)");
        }
    }
}
