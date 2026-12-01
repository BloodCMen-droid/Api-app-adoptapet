package com.adoptapet.repository;

import com.adoptapet.model.SolicitudAdopcion;
import com.adoptapet.model.enums.EstadoSolicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SolicitudAdopcionRepository extends JpaRepository<SolicitudAdopcion, Long> {

    List<SolicitudAdopcion> findByFirebaseUidOrderByFechaSolicitudDesc(String firebaseUid);

    boolean existsByFirebaseUidAndMascotaIdAndEstadoIn(String firebaseUid, Long mascotaId,
                                                       Collection<EstadoSolicitud> estados);

    boolean existsByMascotaIdAndEstadoInAndIdNot(Long mascotaId, Collection<EstadoSolicitud> estados, Long id);

    @Query("""
            SELECT s FROM SolicitudAdopcion s
            WHERE (:estado IS NULL OR s.estado = :estado)
              AND (:mascotaId IS NULL OR s.mascota.id = :mascotaId)
            """)
    Page<SolicitudAdopcion> buscarAdmin(@Param("estado") EstadoSolicitud estado,
                                        @Param("mascotaId") Long mascotaId,
                                        Pageable pageable);
}
