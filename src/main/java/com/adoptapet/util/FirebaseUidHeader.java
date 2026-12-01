package com.adoptapet.util;

import com.adoptapet.exception.BusinessException;

/**
 * Identificación del usuario sin seguridad en el backend.
 * La app iOS envía el UID de Firebase en el encabezado {@value #NOMBRE}.
 *
 * IMPORTANTE: el backend NO verifica este UID. Es una solución solo para desarrollo y pruebas;
 * no debe considerarse una protección de datos para producción.
 */
public final class FirebaseUidHeader {

    public static final String NOMBRE = "X-Firebase-Uid";

    private FirebaseUidHeader() {
    }

    /** Devuelve el UID sin espacios o lanza 400 si llegó vacío. */
    public static String validar(String firebaseUid) {
        if (firebaseUid == null || firebaseUid.isBlank()) {
            throw new BusinessException("El encabezado " + NOMBRE + " es obligatorio y no puede estar vacío");
        }
        return firebaseUid.trim();
    }
}
