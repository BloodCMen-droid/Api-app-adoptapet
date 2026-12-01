package com.adoptapet.repository;

import com.adoptapet.model.UsuarioMascota;
import com.adoptapet.model.UsuarioMascotaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioMascotaRepository extends JpaRepository<UsuarioMascota, UsuarioMascotaId> {

    List<UsuarioMascota> findByUsuarioFirebaseUidOrderByFechaRegistroDesc(String firebaseUid);
}
