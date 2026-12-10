package com.ecomarket.controller;

import com.ecomarket.service.StoreService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// S01-S02: el controller atiende HTTP y delega la preparación de los datos en un servicio.
@RestController
@Tag(name = "Tienda", description = "Información fija de EcoMarket")
public class StoreController {

    // final: la dependencia es obligatoria y no cambia después de construir el controller.
    private final StoreService storeService;

    // Spring entrega el bean aquí: no creamos el servicio con new dentro del controller.
    // Como es el único constructor, no hace falta @Autowired.
    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/api/store")
    public Map<String, String> store() {
        return storeService.getStore();
    }
}
