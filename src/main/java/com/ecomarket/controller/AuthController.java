package com.ecomarket.controller;

import com.ecomarket.dto.LoginRequest;
import com.ecomarket.dto.TokenResponse;
import com.ecomarket.dto.UserResponse;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión y consulta de identidad con JWT")
@ApiResponse(responseCode = "401", description = "Credenciales o token inválidos",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Público. Verifica credenciales antes de emitir JWT.")
    @ApiResponse(responseCode = "200", description = "JWT emitido", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Entrada inválida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ValidationProblemDetail.class)))
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Consultar mi identidad", description = "Requiere token válido. No devuelve contraseñas ni el token.")
    @ApiResponse(responseCode = "200", description = "Usuario autenticado", useReturnTypeSchema = true)
    public UserResponse me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .toList();
        return new UserResponse(authentication.getName(), roles);
    }
}
