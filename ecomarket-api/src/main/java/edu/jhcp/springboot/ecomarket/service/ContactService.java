package edu.jhcp.springboot.ecomarket.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Datos de contacto ficticios: dominio example.com; el teléfono es texto, no número.
// @Service: el escaneo de Spring registra esta clase como bean.
@Service
public class ContactService {

    public Map<String, String> getContact() {
        // El servicio prepara los datos; Spring MVC convierte el mapa a JSON.
        return Map.of(
                "email", "contacto@ecomarket.example.com",
                "phone", "+57 300 000 0000",
                "address", "Calle Ejemplo 123, Cúcuta"
        );
    }
}
