package com.ecomarket.dto;

/**
 * Respuesta del login con JWT emitido. expiresIn expresa segundos, no una fecha.
 */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
