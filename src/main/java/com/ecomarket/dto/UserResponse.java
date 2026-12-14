package com.ecomarket.dto;

/**
 * Identidad del usuario autenticado devuelta por /api/auth/me.
 */
public record UserResponse(String username) {
}
