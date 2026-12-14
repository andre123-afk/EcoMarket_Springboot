package com.ecomarket.service;

import com.ecomarket.dto.LoginRequest;
import com.ecomarket.dto.TokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Verifica credenciales con AuthenticationManager y emite el JWT correspondiente.
 */
@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken attempt =
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password());
        // DaoAuthenticationProvider comprueba la contraseña. Si falla, lanza
        // BadCredentialsException y el método termina antes de emitir el JWT.
        Authentication authenticated = authenticationManager.authenticate(attempt);
        return jwtService.issue(authenticated);
    }
}
