package com.adoptapet.service.impl;

import com.adoptapet.dto.response.UsuarioResponse;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Usuario;
import com.adoptapet.repository.UsuarioRepository;
import com.adoptapet.service.UsuarioService;
import com.adoptapet.util.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public SyncResult sincronizar(String firebaseUid) {
        Optional<Usuario> existente = usuarioRepository.findByFirebaseUid(firebaseUid);
        if (existente.isPresent()) {
            return new SyncResult(DtoMapper.toUsuario(existente.get()), false);
        }
        Usuario nuevo = usuarioRepository.save(new Usuario(firebaseUid));
        return new SyncResult(DtoMapper.toUsuario(nuevo), true);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerActual(String firebaseUid) {
        return usuarioRepository.findByFirebaseUid(firebaseUid)
                .map(DtoMapper::toUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario no está sincronizado. Llame primero a POST /api/v1/usuarios/sync"));
    }

    @Override
    @Transactional
    public Usuario obtenerOCrear(String firebaseUid) {
        return usuarioRepository.findByFirebaseUid(firebaseUid)
                .orElseGet(() -> usuarioRepository.save(new Usuario(firebaseUid)));
    }
}
