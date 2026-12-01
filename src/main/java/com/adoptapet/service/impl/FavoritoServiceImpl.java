package com.adoptapet.service.impl;

import com.adoptapet.dto.response.FavoritoResponse;
import com.adoptapet.exception.ConflictException;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.Usuario;
import com.adoptapet.model.UsuarioMascota;
import com.adoptapet.model.UsuarioMascotaId;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.repository.UsuarioMascotaRepository;
import com.adoptapet.repository.UsuarioRepository;
import com.adoptapet.service.FavoritoService;
import com.adoptapet.service.MascotaService;
import com.adoptapet.service.UsuarioService;
import com.adoptapet.util.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Favoritos: un usuario solo opera sobre los suyos (UID del encabezado X-Firebase-Uid).
 * Se conservan favoritos de mascotas ya adoptadas mostrando su estado actual.
 */
@Service
public class FavoritoServiceImpl implements FavoritoService {

    private final UsuarioMascotaRepository favoritoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final MascotaService mascotaService;

    public FavoritoServiceImpl(UsuarioMascotaRepository favoritoRepository,
                               UsuarioRepository usuarioRepository,
                               UsuarioService usuarioService,
                               MascotaService mascotaService) {
        this.favoritoRepository = favoritoRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.mascotaService = mascotaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavoritoResponse> listar(String firebaseUid) {
        return favoritoRepository.findByUsuarioFirebaseUidOrderByFechaRegistroDesc(firebaseUid).stream()
                .map(DtoMapper::toFavorito)
                .toList();
    }

    @Override
    @Transactional
    public FavoritoResponse agregar(String firebaseUid, Long mascotaId) {
        Mascota mascota = mascotaService.buscarEntidad(mascotaId);
        if (mascota.getEstado() == EstadoMascota.DESACTIVADA) {
            throw new ResourceNotFoundException("Mascota no encontrada: " + mascotaId);
        }
        Usuario usuario = usuarioService.obtenerOCrear(firebaseUid);

        UsuarioMascotaId id = new UsuarioMascotaId(usuario.getId(), mascota.getId());
        if (favoritoRepository.existsById(id)) {
            throw new ConflictException("La mascota ya está en sus favoritos");
        }
        UsuarioMascota favorito = favoritoRepository.save(new UsuarioMascota(usuario, mascota));
        return DtoMapper.toFavorito(favorito);
    }

    @Override
    @Transactional
    public void quitar(String firebaseUid, Long mascotaId) {
        Usuario usuario = usuarioRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new ResourceNotFoundException("La mascota no está en sus favoritos"));
        UsuarioMascotaId id = new UsuarioMascotaId(usuario.getId(), mascotaId);
        if (!favoritoRepository.existsById(id)) {
            throw new ResourceNotFoundException("La mascota no está en sus favoritos");
        }
        favoritoRepository.deleteById(id);
    }
}
