package com.ecomarket.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

// S06: Spring encuentra esta configuración porque está bajo el paquete de EcoMarketApplication.
// La dependencia springdoc ya genera la documentación; esta clase personaliza su portada.
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "EcoMarket API",
        version = "2.0",
        description = "Tienda ecológica: catálogo, carrito, pedidos, pagos simulados y mensajes de contacto.",
        contact = @Contact(name = "Equipo EcoMarket")
))
public class OpenApiConfig {
    // No crea endpoints de negocio ni altera la base de datos.
}
