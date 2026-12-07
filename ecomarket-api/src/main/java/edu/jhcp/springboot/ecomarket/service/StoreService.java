package edu.jhcp.springboot.ecomarket.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Información de la tienda (página Nosotros).
// @Service: el escaneo de Spring registra esta clase como bean.
@Service
public class StoreService {

    public Map<String, String> getStore() {
        // El servicio prepara los datos; Spring MVC convierte el mapa a JSON.
        return Map.of(
                "name", "EcoMarket",
                "description", "Productos ecológicos y biodegradables para un estilo de vida consciente",
                "city", "Cúcuta"
        );
    }
}
