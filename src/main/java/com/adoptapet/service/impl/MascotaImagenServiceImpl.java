package com.adoptapet.service.impl;

import com.adoptapet.dto.response.ImagenResponse;
import com.adoptapet.exception.BusinessException;
import com.adoptapet.exception.ImageStorageException;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.MascotaImagen;
import com.adoptapet.repository.MascotaImagenRepository;
import com.adoptapet.repository.MascotaRepository;
import com.adoptapet.service.ImageStorageService;
import com.adoptapet.service.MascotaImagenService;
import com.adoptapet.util.DtoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gestión de imágenes. Regla: exactamente una imagen principal por mascota
 * (la primera subida queda como principal; al borrar la principal se promueve la siguiente).
 */
@Service
public class MascotaImagenServiceImpl implements MascotaImagenService {

    private static final Logger log = LoggerFactory.getLogger(MascotaImagenServiceImpl.class);

    private final MascotaRepository mascotaRepository;
    private final MascotaImagenRepository imagenRepository;
    private final ImageStorageService storageService;

    public MascotaImagenServiceImpl(MascotaRepository mascotaRepository,
                                    MascotaImagenRepository imagenRepository,
                                    ImageStorageService storageService) {
        this.mascotaRepository = mascotaRepository;
        this.imagenRepository = imagenRepository;
        this.storageService = storageService;
    }

    @Override
    @Transactional
    public ImagenResponse subir(Long mascotaId, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessException("Debe enviar un archivo de imagen en el campo 'archivo'");
        }
        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("El archivo debe ser una imagen (jpg, png, webp, etc.)");
        }

        Mascota mascota = buscarMascota(mascotaId);
        ImageStorageService.StoredImage subida = storageService.subir(archivo);

        try {
            MascotaImagen imagen = new MascotaImagen();
            imagen.setUrl(subida.url());
            imagen.setPublicId(subida.publicId());
            imagen.setEsPrincipal(mascota.getImagenes().isEmpty());
            imagen.setOrden(siguienteOrden(mascota));
            mascota.agregarImagen(imagen);
            return DtoMapper.toImagen(imagenRepository.save(imagen));
        } catch (RuntimeException e) {
            // Compensación: si falla la BD, no dejar la imagen huérfana en Cloudinary.
            eliminarDeStorageSinFallar(subida.publicId());
            throw e;
        }
    }

    @Override
    @Transactional
    public List<ImagenResponse> marcarPrincipal(Long mascotaId, Long imagenId) {
        Mascota mascota = buscarMascota(mascotaId);
        MascotaImagen elegida = buscarImagen(mascota, imagenId);
        mascota.getImagenes().forEach(i -> i.setEsPrincipal(i.getId().equals(elegida.getId())));
        mascotaRepository.saveAndFlush(mascota);
        return DtoMapper.toImagenes(mascota);
    }

    @Override
    @Transactional
    public List<ImagenResponse> reordenar(Long mascotaId, List<Long> imagenIds) {
        Mascota mascota = buscarMascota(mascotaId);
        Set<Long> actuales = mascota.getImagenes().stream().map(MascotaImagen::getId).collect(Collectors.toSet());
        Set<Long> recibidos = new HashSet<>(imagenIds);
        if (recibidos.size() != imagenIds.size() || !recibidos.equals(actuales)) {
            throw new BusinessException("La lista debe contener exactamente los IDs de todas las imágenes "
                    + "de la mascota, sin repetir. IDs actuales: " + actuales);
        }
        for (int i = 0; i < imagenIds.size(); i++) {
            Long id = imagenIds.get(i);
            int orden = i + 1;
            mascota.getImagenes().stream()
                    .filter(img -> img.getId().equals(id))
                    .findFirst()
                    .ifPresent(img -> img.setOrden(orden));
        }
        mascota.getImagenes().sort((a, b) -> Integer.compare(a.getOrden(), b.getOrden()));
        mascotaRepository.saveAndFlush(mascota);
        return DtoMapper.toImagenes(mascota);
    }

    @Override
    @Transactional
    public void eliminar(Long mascotaId, Long imagenId) {
        Mascota mascota = buscarMascota(mascotaId);
        MascotaImagen imagen = buscarImagen(mascota, imagenId);
        boolean eraPrincipal = imagen.isEsPrincipal();
        String publicId = imagen.getPublicId();

        mascota.getImagenes().remove(imagen); // orphanRemoval elimina el registro
        if (eraPrincipal && !mascota.getImagenes().isEmpty()) {
            mascota.getImagenes().getFirst().setEsPrincipal(true);
        }
        mascotaRepository.saveAndFlush(mascota);

        storageService.eliminar(publicId);
    }

    private Mascota buscarMascota(Long mascotaId) {
        return mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada: " + mascotaId));
    }

    private MascotaImagen buscarImagen(Mascota mascota, Long imagenId) {
        return mascota.getImagenes().stream()
                .filter(i -> i.getId().equals(imagenId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Imagen " + imagenId + " no encontrada para la mascota " + mascota.getId()));
    }

    private int siguienteOrden(Mascota mascota) {
        return mascota.getImagenes().stream()
                .map(MascotaImagen::getOrden)
                .filter(o -> o != null)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private void eliminarDeStorageSinFallar(String publicId) {
        try {
            storageService.eliminar(publicId);
        } catch (ImageStorageException e) {
            log.warn("No se pudo revertir la subida en Cloudinary (public_id={})", publicId, e);
        }
    }
}
