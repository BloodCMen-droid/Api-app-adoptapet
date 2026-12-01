package com.adoptapet.dto.response;

import java.math.BigDecimal;

public record RefugioResponse(Long id, String nombre, String direccion, BigDecimal latitud, BigDecimal longitud) {
}
