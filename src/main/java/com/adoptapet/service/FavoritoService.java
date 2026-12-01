package com.adoptapet.service;

import com.adoptapet.dto.response.FavoritoResponse;

import java.util.List;

public interface FavoritoService {

    List<FavoritoResponse> listar(String firebaseUid);

    FavoritoResponse agregar(String firebaseUid, Long mascotaId);

    void quitar(String firebaseUid, Long mascotaId);
}
