package edu.jhcp.springboot.ecomarket.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Horario de atención de la tienda.
// @Service: el escaneo de Spring registra esta clase como bean.
@Service
public class ScheduleService {

    public Map<String, String> getSchedule() {
        // El servicio prepara los datos; Spring MVC convierte el mapa a JSON.
        return Map.of(
                "days", "Lunes a sábado",
                "openingTime", "08:00",
                "closingTime", "18:00"
        );
    }
}
