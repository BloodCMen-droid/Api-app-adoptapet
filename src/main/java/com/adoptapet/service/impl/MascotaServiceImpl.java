package com.adoptapet.service.impl;

import com.adoptapet.dto.request.MascotaRequest;
import com.adoptapet.dto.response.MascotaResponse;
import com.adoptapet.dto.response.MascotaResumenResponse;
import com.adoptapet.dto.response.PageResponse;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import com.adoptapet.repository.MascotaRepository;
import com.adoptapet.service.MascotaService;
import com.adoptapet.util.DtoMapper;
import com.adoptapet.util.Paginacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class MascotaServiceImpl implements MascotaService {

    private final MascotaRepository mascotaRepository;

    public MascotaServiceImpl(MascotaRepository mascotaRepository) {
        this.mascotaRepository = mascotaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MascotaResumenResponse> listarCatalogo(TipoMascota tipo, EstadoMascota estado, String q,
                                                               int page, int size) {
        String patron = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        Page<Mascota> resultado = mascotaRepository.buscarCatalogo(
                EstadoMascota.DESACTIVADA, tipo, estado, patron,
                Paginacion.crear(page, size, Sort.by(Sort.Direction.DESC, "fechaRegistro")));
        return PageResponse.of(resultado, DtoMapper::toMascotaResumen);
    }

    @Override
    @Transactional(readOnly = true)
    public MascotaResponse obtenerDetalle(Long id, boolean esAdmin) {
        Mascota mascota = buscarEntidad(id);
        // Una mascota desactivada deja de aparecer en el catálogo público.
        if (mascota.getEstado() == EstadoMascota.DESACTIVADA && !esAdmin) {
            throw new ResourceNotFoundException("Mascota no encontrada: " + id);
        }
        return DtoMapper.toMascota(mascota);
    }

    @Override
    @Transactional
    public MascotaResponse crear(MascotaRequest request) {
        Mascota mascota = new Mascota();
        aplicarDatos(mascota, request);
        mascota.setEstado(EstadoMascota.DISPONIBLE);
        return DtoMapper.toMascota(mascotaRepository.save(mascota));
    }

    @Override
    @Transactional
    public MascotaResponse actualizar(Long id, MascotaRequest request) {
        Mascota mascota = buscarEntidad(id);
        aplicarDatos(mascota, request);
        return DtoMapper.toMascota(mascotaRepository.saveAndFlush(mascota));
    }

    @Override
    @Transactional
    public MascotaResponse cambiarEstado(Long id, EstadoMascota estado) {
        Mascota mascota = buscarEntidad(id);
        mascota.setEstado(estado);
        return DtoMapper.toMascota(mascotaRepository.saveAndFlush(mascota));
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Mascota mascota = buscarEntidad(id);
        mascota.setEstado(EstadoMascota.DESACTIVADA);
        mascotaRepository.save(mascota);
    }

    @Override
    @Transactional(readOnly = true)
    public Mascota buscarEntidad(Long id) {
        return mascotaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada: " + id));
    }

    private void aplicarDatos(Mascota mascota, MascotaRequest request) {
        mascota.setNombre(request.nombre().trim());
        mascota.setTipo(request.tipo());
        mascota.setDescripcion(request.descripcion());
        mascota.setEdad(request.edad());
    }
}
