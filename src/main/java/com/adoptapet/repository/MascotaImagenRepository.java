package com.adoptapet.repository;

import com.adoptapet.model.MascotaImagen;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MascotaImagenRepository extends JpaRepository<MascotaImagen, Long> {
}
