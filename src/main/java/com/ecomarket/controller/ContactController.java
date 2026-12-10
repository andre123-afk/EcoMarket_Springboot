package com.ecomarket.controller;

import com.ecomarket.service.ContactService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// S01-S02: el controller atiende HTTP y delega la preparación de los datos en un servicio.
@RestController
@Tag(name = "Tienda", description = "Información fija de EcoMarket")
public class ContactController {

    // final: la dependencia es obligatoria y no cambia después de construir el controller.
    private final ContactService contactService;

    // Spring entrega el bean aquí: no creamos el servicio con new dentro del controller.
    // Como es el único constructor, no hace falta @Autowired.
    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/api/contact")
    public Map<String, String> contact() {
        return contactService.getContact();
    }
}
