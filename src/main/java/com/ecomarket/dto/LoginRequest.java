package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credenciales de inicio de sesión. Nunca registrar su contenido ni incluirlo en el JWT.
 */
public record LoginRequest(
        @NotBlank @Size(max = 80) @Schema(example = "admin") String username,
        @NotBlank @Size(max = 72) @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
}
