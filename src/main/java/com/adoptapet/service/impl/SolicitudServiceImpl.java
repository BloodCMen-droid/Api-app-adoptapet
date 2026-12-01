package com.adoptapet.service.impl;

import com.adoptapet.dto.request.SolicitudRequest;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.exception.ConflictException;
import com.adoptapet.exception.ForbiddenException;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.SolicitudAdopcion;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.EstadoSolicitud;
import com.adoptapet.repository.SolicitudAdopcionRepository;
import com.adoptapet.service.MascotaService;
import com.adoptapet.service.SolicitudService;
import com.adoptapet.util.DtoMapper;
import com.adoptapet.util.Paginacion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Reglas:
 * - No se aceptan solicitudes sobre mascotas ADOPTADA o DESACTIVADA (409).
 * - El firebase_uid se recibe del encabezado X-Firebase-Uid (nunca del body).
 * - El adoptante solo consulta sus propias solicitudes (403 si no es el dueño).
 * - Opcional (adoptapet.solicitudes.marcar-en-proceso): al crear, la mascota DISPONIBLE pasa a EN_PROCESO.
 */
@Service
public class SolicitudServiceImpl implements SolicitudService {

    private static final Set<EstadoSolicitud> ACTIVAS = EnumSet.of(EstadoSolicitud.ENVIADA, EstadoSolicitud.EN_REVISION);
    private static final Set<EstadoMascota> NO_DISPONIBLES = EnumSet.of(EstadoMascota.ADOPTADA, EstadoMascota.DESACTIVADA);

    private final SolicitudAdopcionRepository solicitudRepository;
    private final MascotaService mascotaService;
    private final boolean marcarEnProceso;

    public SolicitudServiceImpl(SolicitudAdopcionRepository solicitudRepository,
                                MascotaService mascotaService,
                                @Value("${adoptapet.solicitudes.marcar-en-proceso:true}") boolean marcarEnProceso) {
        this.solicitudRepository = solicitudRepository;
        this.mascotaService = mascotaService;
        this.marcarEnProceso = marcarEnProceso;
    }

    @Override
    @Transactional
    public SolicitudResponse crear(String firebaseUid, SolicitudRequest request) {
        Mascota mascota = mascotaService.buscarEntidad(request.mascotaId());
        if (NO_DISPONIBLES.contains(mascota.getEstado())) {
            throw new ConflictException("La mascota no está disponible para adopción (estado: "
                    + mascota.getEstado() + ")");
        }
        if (solicitudRepository.existsByFirebaseUidAndMascotaIdAndEstadoIn(firebaseUid, mascota.getId(), ACTIVAS)) {
            throw new ConflictException("Ya tiene una solicitud activa para esta mascota");
        }

        SolicitudAdopcion solicitud = new SolicitudAdopcion();
        solicitud.setFirebaseUid(firebaseUid);
        solicitud.setMascota(mascota);
        solicitud.setNombres(request.nombres().trim());
        solicitud.setApellidos(request.apellidos().trim());
        solicitud.setDni(request.dni().trim());
        solicitud.setEdad(request.edad());
        solicitud.setEstadoCivil(request.estadoCivil());
        solicitud.setTelefono(request.telefono().trim());
        solicitud.setCorreo(request.correo().trim());
        solicitud.setDireccion(request.direccion().trim());
        solicitud.setMotivoAdopcion(request.motivoAdopcion());
        solicitud.setEstado(EstadoSolicitud.ENVIADA);

        if (marcarEnProceso && mascota.getEstado() == EstadoMascota.DISPONIBLE) {
            mascota.setEstado(EstadoMascota.EN_PROCESO);
        }
        return DtoMapper.toSolicitud(solicitudRepository.save(solicitud));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarMias(String firebaseUid) {
        return solicitudRepository.findByFirebaseUidOrderByFechaSolicitudDesc(firebaseUid).stream()
                .map(DtoMapper::toSolicitud)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SolicitudResponse obtenerMia(String firebaseUid, Long id) {
        SolicitudAdopcion solicitud = buscar(id);
        if (!solicitud.getFirebaseUid().equals(firebaseUid)) {
            throw new ForbiddenException("La solicitud no le pertenece");
        }
        return DtoMapper.toSolicitud(solicitud);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SolicitudResponse> listarAdmin(EstadoSolicitud estado, Long mascotaId, int page, int size) {
        return PageResponse.of(
                solicitudRepository.buscarAdmin(estado, mascotaId,
                        Paginacion.crear(page, size, Sort.by(Sort.Direction.DESC, "fechaSolicitud"))),
                DtoMapper::toSolicitud);
    }

    @Override
    @Transactional(readOnly = true)
    public SolicitudResponse obtenerAdmin(Long id) {
        return DtoMapper.toSolicitud(buscar(id));
    }

    @Override
    @Transactional
    public SolicitudResponse cambiarEstado(Long id, EstadoSolicitud estado) {
        SolicitudAdopcion solicitud = buscar(id);
        solicitud.setEstado(estado);

        Mascota mascota = solicitud.getMascota();
        if (estado == EstadoSolicitud.APROBADA) {
            mascota.setEstado(EstadoMascota.ADOPTADA);
        } else if (estado == EstadoSolicitud.RECHAZADA
                && mascota.getEstado() == EstadoMascota.EN_PROCESO
                && !solicitudRepository.existsByMascotaIdAndEstadoInAndIdNot(mascota.getId(), ACTIVAS, id)) {
            // Sin otras solicitudes activas, la mascota vuelve a estar disponible.
            mascota.setEstado(EstadoMascota.DISPONIBLE);
        }
        return DtoMapper.toSolicitud(solicitudRepository.saveAndFlush(solicitud));
    }

    private SolicitudAdopcion buscar(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada: " + id));
    }
}
