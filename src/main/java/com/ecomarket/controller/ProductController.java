package com.ecomarket.controller;

import com.ecomarket.dto.ProductRequest;
import com.ecomarket.dto.ProductResponse;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.ProductService;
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

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@ApiResponse(responseCode = "500", description = "Error interno; usar instance para consultar al soporte",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@RestController
@RequestMapping("/api/products")
@Tag(name = "Productos", description = "Catálogo: consultas, filtros y CRUD")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Todos los productos o los de una categoría. "
            + "Una categoría sin coincidencias devuelve 200 y una lista vacía.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de productos", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "categoryId no es un número entero",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<ProductResponse> findProducts(
            @Parameter(description = "ID de categoría. Omitir para ver todos.", example = "3")
            @RequestParam(name = "categoryId", required = false) Long categoryId) {
        return productService.findProducts(categoryId);
    }

    @GetMapping("/available")
    @Operation(summary = "Productos que se pueden comprar", description = "Publicados y con stock mayor que cero.")
    @ApiResponse(responseCode = "200", description = "Lista, posiblemente vacía", useReturnTypeSchema = true)
    public List<ProductResponse> findAvailableProducts() {
        return productService.findAvailableProducts();
    }

    @GetMapping("/featured")
    @Operation(summary = "Productos destacados", description = "Hasta 6 productos comprables para la página de inicio.")
    @ApiResponse(responseCode = "200", description = "Lista de destacados", useReturnTypeSchema = true)
    public List<ProductResponse> findFeaturedProducts() {
        return productService.findFeaturedProducts();
    }

    @GetMapping("/by-price")
    @Operation(summary = "Filtrar por precio máximo", description = "Precio menor o igual al máximo (límite incluido). "
            + "No filtra por disponibilidad. Un máximo negativo responde 400.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Productos que cumplen el máximo", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Falta maxPrice, no es numérico o es negativo",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<ProductResponse> findProductsWithMaxPrice(
            @Parameter(description = "Precio máximo en USD", example = "10")
            @RequestParam("maxPrice") BigDecimal maxPrice) {
        return productService.findProductsWithMaxPrice(maxPrice);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "404", description = "El producto no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ProductResponse findById(@Parameter(description = "ID del producto", example = "1")
                                    @PathVariable("id") Long id) {
        return productService.findById(id);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear un producto", description = "MySQL asigna el ID. La categoría debe existir.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado", useReturnTypeSchema = true,
                headers = @Header(name = "Location", description = "Ruta del producto creado",
                        schema = @Schema(type = "string", example = "/api/products/13"))),
        @ApiResponse(responseCode = "400", description = "Campos inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "La categoría no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.create(request);
        // 201 Created + cabecera Location con la URL del nuevo recurso.
        return ResponseEntity.created(URI.create("/api/products/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar un producto", description = "Sustituye todos los campos editables y conserva el ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Campos inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "El producto o la categoría no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ProductResponse update(@Parameter(description = "ID del producto", example = "1")
                                  @PathVariable("id") Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar un producto", description = "Primero debe estar como no disponible "
            + "(available=false) y no debe aparecer en pedidos; si no, responde 409.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Producto eliminado", content = @Content),
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "El producto no existe",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Sigue disponible o tiene pedidos",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@Parameter(description = "ID del producto", example = "13")
                                       @PathVariable("id") Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build(); // 204 sin cuerpo.
    }
}
