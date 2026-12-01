package com.adoptapet.util;

import com.adoptapet.dto.response.FavoritoResponse;
import com.adoptapet.dto.response.ImagenResponse;
import com.adoptapet.dto.response.MascotaResponse;
import com.adoptapet.dto.response.MascotaResumenResponse;
import com.adoptapet.dto.response.RefugioResponse;
import com.adoptapet.dto.response.SolicitudResponse;
import com.adoptapet.dto.response.UsuarioResponse;
import com.adoptapet.model.Mascota;
import com.adoptapet.model.MascotaImagen;
import com.adoptapet.model.Refugio;
import com.adoptapet.model.SolicitudAdopcion;
import com.adoptapet.model.Usuario;
import com.adoptapet.model.UsuarioMascota;

import java.util.List;

/** Mapeo manual Entity → DTO (las entidades JPA nunca se exponen en el JSON). */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UsuarioResponse toUsuario(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getFirebaseUid());
    }

    public static ImagenResponse toImagen(MascotaImagen i) {
        return new ImagenResponse(i.getId(), i.getUrl(), i.isEsPrincipal(), i.getOrden());
    }

    public static List<ImagenResponse> toImagenes(Mascota m) {
        return m.getImagenes().stream().map(DtoMapper::toImagen).toList();
    }

    public static MascotaResumenResponse toMascotaResumen(Mascota m) {
        return new MascotaResumenResponse(m.getId(), m.getNombre(), m.getTipo(), m.getEdad(), m.getEstado(),
                imagenPrincipalUrl(m));
    }

    public static MascotaResponse toMascota(Mascota m) {
        return new MascotaResponse(m.getId(), m.getNombre(), m.getTipo(), m.getDescripcion(), m.getEdad(),
                m.getEstado(), m.getFechaRegistro(), m.getFechaActualizacion(), toImagenes(m));
    }

    public static FavoritoResponse toFavorito(UsuarioMascota f) {
        Mascota m = f.getMascota();
        return new FavoritoResponse(m.getId(), m.getNombre(), m.getTipo(), m.getEstado(),
                imagenPrincipalUrl(m), f.getFechaRegistro());
    }

    public static SolicitudResponse toSolicitud(SolicitudAdopcion s) {
        return new SolicitudResponse(s.getId(), s.getFirebaseUid(), s.getMascota().getId(), s.getMascota().getNombre(),
                s.getNombres(), s.getApellidos(), s.getDni(), s.getEdad(), s.getEstadoCivil(), s.getTelefono(),
                s.getCorreo(), s.getDireccion(), s.getMotivoAdopcion(), s.getEstado(), s.getFechaSolicitud(),
                s.getFechaActualizacion());
    }

    public static RefugioResponse toRefugio(Refugio r) {
        return new RefugioResponse(r.getId(), r.getNombre(), r.getDireccion(), r.getLatitud(), r.getLongitud());
    }

    private static String imagenPrincipalUrl(Mascota m) {
        return m.getImagenPrincipal().map(MascotaImagen::getUrl).orElse(null);
    }
}
