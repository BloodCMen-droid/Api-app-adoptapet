package com.adoptapet.service;

import com.adoptapet.dto.request.SolicitudRequest;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.exception.ConflictException;
import com.adoptapet.exception.ForbiddenException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.SolicitudAdopcion;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.EstadoSolicitud;
import com.adoptapet.model.enums.TipoMascota;
import com.adoptapet.repository.SolicitudAdopcionRepository;
import com.adoptapet.service.impl.SolicitudServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceImplTest {

    @Mock
    private SolicitudAdopcionRepository solicitudRepository;

    @Mock
    private MascotaService mascotaService;

    private SolicitudServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SolicitudServiceImpl(solicitudRepository, mascotaService, true);
    }

    @Test
    void rechazaSolicitudSobreMascotaAdoptada() {
        when(mascotaService.buscarEntidad(1L)).thenReturn(mascota(1L, EstadoMascota.ADOPTADA));

        assertThatThrownBy(() -> service.crear("uid-1", request(1L)))
                .isInstanceOf(ConflictException.class);
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void rechazaSolicitudSobreMascotaDesactivada() {
        when(mascotaService.buscarEntidad(1L)).thenReturn(mascota(1L, EstadoMascota.DESACTIVADA));

        assertThatThrownBy(() -> service.crear("uid-1", request(1L)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void creaSolicitudConUidDelTokenYPasaMascotaAEnProceso() {
        Mascota mascota = mascota(1L, EstadoMascota.DISPONIBLE);
        when(mascotaService.buscarEntidad(1L)).thenReturn(mascota);
        when(solicitudRepository.save(any(SolicitudAdopcion.class))).thenAnswer(inv -> {
            SolicitudAdopcion s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        SolicitudResponse respuesta = service.crear("uid-1", request(1L));

        assertThat(respuesta.firebaseUid()).isEqualTo("uid-1");
        assertThat(respuesta.estado()).isEqualTo(EstadoSolicitud.ENVIADA);
        assertThat(mascota.getEstado()).isEqualTo(EstadoMascota.EN_PROCESO);
    }

    @Test
    void noPermiteVerSolicitudDeOtroUsuario() {
        SolicitudAdopcion ajena = new SolicitudAdopcion();
        ajena.setId(5L);
        ajena.setFirebaseUid("otro-uid");
        ajena.setMascota(mascota(1L, EstadoMascota.EN_PROCESO));
        when(solicitudRepository.findById(5L)).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> service.obtenerMia("uid-1", 5L))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void aprobarSolicitudMarcaMascotaComoAdoptada() {
        Mascota mascota = mascota(1L, EstadoMascota.EN_PROCESO);
        SolicitudAdopcion solicitud = new SolicitudAdopcion();
        solicitud.setId(7L);
        solicitud.setFirebaseUid("uid-1");
        solicitud.setMascota(mascota);
        solicitud.setEstado(EstadoSolicitud.EN_REVISION);
        when(solicitudRepository.findById(7L)).thenReturn(Optional.of(solicitud));
        when(solicitudRepository.saveAndFlush(solicitud)).thenReturn(solicitud);

        service.cambiarEstado(7L, EstadoSolicitud.APROBADA);

        assertThat(mascota.getEstado()).isEqualTo(EstadoMascota.ADOPTADA);
    }

    private static Mascota mascota(Long id, EstadoMascota estado) {
        Mascota m = new Mascota();
        m.setId(id);
        m.setNombre("Firulais");
        m.setTipo(TipoMascota.PERRO);
        m.setEstado(estado);
        return m;
    }

    private static SolicitudRequest request(Long mascotaId) {
        return new SolicitudRequest(mascotaId, "Ana", "Pérez", "12345678", 30, "SOLTERA",
                "999888777", "ana@correo.com", "Av. Siempre Viva 123", "Me encantan los perros");
    }
}
