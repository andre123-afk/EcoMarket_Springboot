package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// DTO de entrada. @Schema documenta (S06); las anotaciones Jakarta validan con @Valid (S05).
@Schema(description = "Datos completos para crear o actualizar un producto. No incluye ID.")
public class ProductRequest {
    @Schema(description = "Nombre comercial; no admite solo espacios", example = "Jabón de Carbón Activado")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
    private String name;

    @Schema(description = "Descripción opcional", example = "Jabón artesanal sin empaque plástico")
    @Size(max = 255, message = "La descripción admite hasta 255 caracteres")
    private String description;

    @Schema(description = "Precio mayor que cero, con hasta ocho enteros y dos decimales", example = "5.50")
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    @Digits(integer = 8, fraction = 2, message = "Precio: máximo 8 enteros y 2 decimales")
    private BigDecimal price;

    @Schema(description = "Unidades en bodega", example = "30")
    @NotNull(message = "El stock es obligatorio")
    @DecimalMin(value = "0", message = "El stock no puede ser negativo")
    @Digits(integer = 6, fraction = 0, message = "Stock: número entero de hasta 6 cifras")
    private Integer stock;

    // Boolean permite distinguir "false" de un campo omitido (null).
    @Schema(description = "Publicado para la venta. false también es válido", example = "true")
    @NotNull(message = "La disponibilidad es obligatoria")
    private Boolean available;

    @Schema(description = "Ruta de la imagen dentro de la tienda", example = "/img/products/img3.jpg")
    @Size(max = 255, message = "La ruta de la imagen admite hasta 255 caracteres")
    private String imageUrl;

    @Schema(description = "ID de una categoría existente; consultar GET /api/categories", example = "3")
    @NotNull(message = "La categoría es obligatoria")
    @Positive(message = "El ID de categoría debe ser positivo")
    private Long categoryId;

    public ProductRequest() {
        // El convertidor JSON crea el objeto y luego usa los setters.
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
