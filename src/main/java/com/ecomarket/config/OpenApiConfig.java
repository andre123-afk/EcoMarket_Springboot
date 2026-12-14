package com.ecomarket.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// S06/S08: Spring encuentra esta configuración porque está bajo el paquete de EcoMarketApplication.
// La dependencia springdoc ya genera la documentación; esta clase personaliza su portada y Bearer JWT.
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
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
