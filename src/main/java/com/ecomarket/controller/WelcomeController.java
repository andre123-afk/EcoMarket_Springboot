package com.ecomarket.controller;

import com.ecomarket.service.WelcomeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// S01-S02: el controller atiende HTTP y delega la preparación de los datos en un servicio.
@RestController
@Tag(name = "Tienda", description = "Información fija de EcoMarket")
public class WelcomeController {

    // final: la dependencia es obligatoria y no cambia después de construir el controller.
    private final WelcomeService welcomeService;

    // Spring entrega el bean aquí: no creamos el servicio con new dentro del controller.
    // Como es el único constructor, no hace falta @Autowired.
    public WelcomeController(WelcomeService welcomeService) {
        this.welcomeService = welcomeService;
    }

    @GetMapping("/api/welcome")
    public Map<String, String> welcome() {
        return welcomeService.getWelcome();
    }
}
