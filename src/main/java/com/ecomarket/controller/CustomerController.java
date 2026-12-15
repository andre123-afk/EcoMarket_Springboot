package com.ecomarket.controller;

import com.ecomarket.dto.CustomerRequest;
import com.ecomarket.dto.CustomerResponse;
import com.ecomarket.dto.OrderResponse;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

// Todas las rutas requieren rol ADMIN (ver SecurityConfig).
@RestController
@RequestMapping("/api/customers")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Clientes", description = "Gestión de clientes (solo ADMIN)")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Autenticación requerida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
    @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
})
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @Operation(summary = "Listar clientes", description = "Filtro opcional por nombre o correo.")
    public List<CustomerResponse> findAll(
            @Parameter(example = "ana") @RequestParam(name = "search", required = false) String search) {
        return customerService.findAll(search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un cliente")
    @ApiResponse(responseCode = "404", description = "El cliente no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public CustomerResponse findById(@Parameter(example = "1") @PathVariable("id") Long id) {
        return customerService.findById(id);
    }

    @GetMapping("/{id}/orders")
    @Operation(summary = "Historial de pedidos del cliente")
    @ApiResponse(responseCode = "404", description = "El cliente no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public List<OrderResponse> findOrders(@Parameter(example = "1") @PathVariable("id") Long id) {
        return customerService.findOrders(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cliente creado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Ya existe un cliente con ese correo",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse created = customerService.create(request);
        return ResponseEntity.created(URI.create("/api/customers/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente actualizado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "El cliente no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Correo repetido, o cambio de correo con pedidos",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public CustomerResponse update(@Parameter(example = "1") @PathVariable("id") Long id,
                                   @Valid @RequestBody CustomerRequest request) {
        return customerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un cliente", description = "Solo si no tiene pedidos.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cliente eliminado", content = @Content),
        @ApiResponse(responseCode = "404", description = "El cliente no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "El cliente tiene pedidos",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@Parameter(example = "1") @PathVariable("id") Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
