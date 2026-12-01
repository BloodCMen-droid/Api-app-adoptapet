package com.adoptapet.dto.response;

public record ImagenResponse(Long id, String url, boolean esPrincipal, Integer orden) {
}
