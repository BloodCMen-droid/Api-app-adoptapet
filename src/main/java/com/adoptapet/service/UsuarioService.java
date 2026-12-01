package com.adoptapet.service;

import com.adoptapet.dto.response.UsuarioResponse;
import com.adoptapet.model.Usuario;

public interface UsuarioService {

    /** Resultado de la sincronización: {@code creado} indica si el registro es nuevo (201) o ya existía (200). */
    record SyncResult(UsuarioResponse usuario, boolean creado) {
    }

    SyncResult sincronizar(String firebaseUid);

    UsuarioResponse obtenerActual(String firebaseUid);

    /** Devuelve el usuario del UID o lo crea si aún no existe. */
    Usuario obtenerOCrear(String firebaseUid);
}
