package edu.jhcp.springboot.ecomarket.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Mensaje de bienvenida de la API.
// @Service: el escaneo de Spring registra esta clase como bean.
@Service
public class WelcomeService {

    public Map<String, String> getWelcome() {
        // El servicio prepara los datos; Spring MVC convierte el mapa a JSON.
        return Map.of(
                "application", "EcoMarket API",
                "message", "Bienvenido a EcoMarket",
                "status", "running"
        );
    }
}
