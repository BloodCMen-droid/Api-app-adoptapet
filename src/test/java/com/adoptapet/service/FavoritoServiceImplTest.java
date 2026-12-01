package com.adoptapet.service;

import com.adoptapet.exception.ConflictException;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.Usuario;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import com.adoptapet.repository.UsuarioMascotaRepository;
import com.adoptapet.repository.UsuarioRepository;
import com.adoptapet.service.impl.FavoritoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoritoServiceImplTest {

    @Mock
    private UsuarioMascotaRepository favoritoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private MascotaService mascotaService;

    private FavoritoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FavoritoServiceImpl(favoritoRepository, usuarioRepository, usuarioService, mascotaService);
    }

    @Test
    void favoritoDuplicadoDevuelveConflicto() {
        when(mascotaService.buscarEntidad(5L)).thenReturn(mascota(5L, EstadoMascota.DISPONIBLE));
        Usuario usuario = new Usuario("uid-1");
        usuario.setId(1L);
        when(usuarioService.obtenerOCrear("uid-1")).thenReturn(usuario);
        when(favoritoRepository.existsById(any())).thenReturn(true);

        assertThatThrownBy(() -> service.agregar("uid-1", 5L)).isInstanceOf(ConflictException.class);
        verify(favoritoRepository, never()).save(any());
    }

    @Test
    void noSePuedeAgregarMascotaDesactivada() {
        when(mascotaService.buscarEntidad(5L)).thenReturn(mascota(5L, EstadoMascota.DESACTIVADA));

        assertThatThrownBy(() -> service.agregar("uid-1", 5L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private static Mascota mascota(Long id, EstadoMascota estado) {
        Mascota m = new Mascota();
        m.setId(id);
        m.setNombre("Michi");
        m.setTipo(TipoMascota.GATO);
        m.setEstado(estado);
        return m;
    }
}
