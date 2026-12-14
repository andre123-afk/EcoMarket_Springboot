package com.ecomarket.controller;

import com.ecomarket.dto.OrderRequest;
import com.ecomarket.dto.OrderResponse;
import com.ecomarket.dto.OrderStatusRequest;
import com.ecomarket.dto.PaymentRequest;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@ApiResponse(responseCode = "500", description = "Error interno; usar instance para consultar al soporte",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Pedidos y pagos", description = "Crear pedidos, pagarlos (simulado) y cambiar su estado")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar pedidos", description = "Más recientes primero. Filtro opcional por estado.")
    @ApiResponses({
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<OrderResponse> findAll(
            @Parameter(description = "PENDIENTE, PAGADO, ENVIADO, ENTREGADO o CANCELADO", example = "PAGADO")
            @RequestParam(name = "status", required = false) String status) {
        return orderService.findAll(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un pedido", description = "Incluye sus líneas y el pago, si existe.")
    @ApiResponse(responseCode = "404", description = "El pedido no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse findById(@Parameter(example = "1") @PathVariable("id") Long id) {
        return orderService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Crear un pedido", description = "El servidor toma los precios de la base de datos, "
            + "calcula envío y total y descuenta el stock. El pedido nace PENDIENTE de pago.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido creado", useReturnTypeSchema = true,
                headers = @Header(name = "Location", schema = @Schema(type = "string", example = "/api/orders/1"))),
        @ApiResponse(responseCode = "400", description = "Datos del comprador o líneas inválidas",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Un producto no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Producto agotado, no disponible o sin stock suficiente",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.create(request);
        return ResponseEntity.created(URI.create("/api/orders/" + created.getId())).body(created);
    }

    @PostMapping("/{id}/payment")
    @Operation(summary = "Pagar un pedido (simulado)", description = "Registra el pago por el total del pedido "
            + "y lo pasa a PAGADO. No se envían datos de tarjeta: solo el método.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pago aprobado; devuelve el pedido actualizado",
                useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Método de pago ausente o inválido",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "El pedido no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "El pedido ya fue pagado o está cancelado",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<OrderResponse> pay(@Parameter(example = "1") @PathVariable("id") Long id,
                                             @Valid @RequestBody PaymentRequest request) {
        OrderResponse paid = orderService.pay(id, request);
        return ResponseEntity.created(URI.create("/api/orders/" + id)).body(paid);
    }

    @PutMapping("/{id}/status")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar el estado", description = "PENDIENTE→CANCELADO; PAGADO→ENVIADO o CANCELADO; "
            + "ENVIADO→ENTREGADO. Cancelar devuelve el stock y reembolsa el pago.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "El pedido no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Transición no permitida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public OrderResponse changeStatus(@Parameter(example = "1") @PathVariable("id") Long id,
                                      @Valid @RequestBody OrderStatusRequest request) {
        return orderService.changeStatus(id, request);
    }
}
