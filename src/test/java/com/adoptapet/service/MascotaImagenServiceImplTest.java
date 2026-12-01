package com.adoptapet.service;

import com.adoptapet.dto.response.ImagenResponse;
import com.adoptapet.exception.BusinessException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.MascotaImagen;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import com.adoptapet.repository.MascotaImagenRepository;
import com.adoptapet.repository.MascotaRepository;
import com.adoptapet.service.impl.MascotaImagenServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MascotaImagenServiceImplTest {

    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private MascotaImagenRepository imagenRepository;
    @Mock
    private ImageStorageService storageService;

    private MascotaImagenServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MascotaImagenServiceImpl(mascotaRepository, imagenRepository, storageService);
    }

    @Test
    void primeraImagenQuedaComoPrincipal() {
        Mascota mascota = mascota();
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(storageService.subir(any())).thenReturn(new ImageStorageService.StoredImage("https://img/1.jpg", "pid-1"));
        when(imagenRepository.save(any(MascotaImagen.class))).thenAnswer(inv -> {
            MascotaImagen img = inv.getArgument(0);
            img.setId(100L);
            return img;
        });

        ImagenResponse respuesta = service.subir(1L, archivoImagen());

        assertThat(respuesta.esPrincipal()).isTrue();
        assertThat(respuesta.orden()).isEqualTo(1);
    }

    @Test
    void marcarPrincipalDejaExactamenteUna() {
        Mascota mascota = mascota();
        mascota.agregarImagen(imagen(1L, true, 1));
        mascota.agregarImagen(imagen(2L, false, 2));
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));

        List<ImagenResponse> imagenes = service.marcarPrincipal(1L, 2L);

        assertThat(imagenes).filteredOn(ImagenResponse::esPrincipal).hasSize(1)
                .first().extracting(ImagenResponse::id).isEqualTo(2L);
    }

    @Test
    void alEliminarLaPrincipalSePromueveOtra() {
        Mascota mascota = mascota();
        mascota.agregarImagen(imagen(1L, true, 1));
        mascota.agregarImagen(imagen(2L, false, 2));
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));

        service.eliminar(1L, 1L);

        assertThat(mascota.getImagenes()).hasSize(1);
        assertThat(mascota.getImagenes().getFirst().isEsPrincipal()).isTrue();
        verify(storageService).eliminar("pid-1");
    }

    @Test
    void rechazaArchivoQueNoEsImagen() {
        MockMultipartFile pdf = new MockMultipartFile("archivo", "doc.pdf", "application/pdf", new byte[]{1});

        assertThatThrownBy(() -> service.subir(1L, pdf)).isInstanceOf(BusinessException.class);
    }

    private static Mascota mascota() {
        Mascota m = new Mascota();
        m.setId(1L);
        m.setNombre("Firulais");
        m.setTipo(TipoMascota.PERRO);
        m.setEstado(EstadoMascota.DISPONIBLE);
        return m;
    }

    private static MascotaImagen imagen(Long id, boolean principal, int orden) {
        MascotaImagen img = new MascotaImagen();
        img.setId(id);
        img.setUrl("https://img/" + id + ".jpg");
        img.setPublicId("pid-" + id);
        img.setEsPrincipal(principal);
        img.setOrden(orden);
        return img;
    }

    private static MockMultipartFile archivoImagen() {
        return new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
    }
}
