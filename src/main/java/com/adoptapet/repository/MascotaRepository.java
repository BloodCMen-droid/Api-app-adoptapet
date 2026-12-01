package com.adoptapet.repository;

import com.adoptapet.model.Mascota;
import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    /**
     * Catálogo público: excluye siempre el estado indicado en {@code excluido}
     * (DESACTIVADA) y aplica los filtros opcionales tipo, estado y texto libre.
     * El parámetro {@code q} debe llegar en minúsculas y con comodines (%texto%).
     */
    @Query("""
            SELECT m FROM Mascota m
            WHERE m.estado <> :excluido
              AND (:tipo IS NULL OR m.tipo = :tipo)
              AND (:estado IS NULL OR m.estado = :estado)
              AND (:q IS NULL OR LOWER(m.nombre) LIKE :q OR LOWER(m.descripcion) LIKE :q)
            """)
    Page<Mascota> buscarCatalogo(@Param("excluido") EstadoMascota excluido,
                                 @Param("tipo") TipoMascota tipo,
                                 @Param("estado") EstadoMascota estado,
                                 @Param("q") String q,
                                 Pageable pageable);
}
