package com.ecomarket.dto;

import java.util.List;

/**
 * Identidad del usuario autenticado devuelta por /api/auth/me.
 */
public record UserResponse(String username, List<String> roles) {
}
