package com.ecomarket.controller;

import com.ecomarket.dto.CartQuoteResponse;
import com.ecomarket.dto.CartRequest;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

// El navegador guarda solo IDs y cantidades; el servidor calcula precios, envío y total.
@RestController
@RequestMapping("/api/cart")
@Tag(name = "Carrito", description = "Cotización del carrito calculada en el servidor")
public class CartController {
    private final OrderService orderService;

    public CartController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST porque recibe un cuerpo JSON; no guarda nada en la base de datos.
    @PostMapping("/quote")
    @Operation(summary = "Cotizar el carrito", description = "Devuelve precios actuales, avisos de stock, "
            + "envío (gratis desde 50 USD) y total. No crea pedidos ni descuenta stock.")
    @ApiResponse(responseCode = "400", description = "Líneas inválidas",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ValidationProblemDetail.class)))
    public CartQuoteResponse quote(@Valid @RequestBody CartRequest request) {
        return orderService.quote(request);
    }
}
