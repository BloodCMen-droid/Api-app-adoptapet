package com.adoptapet.repository;

import com.adoptapet.model.Refugio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefugioRepository extends JpaRepository<Refugio, Long> {

    Optional<Refugio> findFirstByOrderByIdAsc();
}
