package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

// DTO de salida (S05): nunca devolvemos la entidad Product directamente.
@Schema(description = "Producto del catálogo")
public class ProductResponse {
    @Schema(example = "1") private final Long id;
    @Schema(example = "Botella Térmica Inox") private final String name;
    private final String description;
    @Schema(example = "24.99") private final BigDecimal price;
    @Schema(description = "Unidades en bodega", example = "25") private final int stock;
    @Schema(description = "Publicado por el administrador") private final boolean available;
    @Schema(description = "Calculado por el servidor: publicado y con stock") private final boolean purchasable;
    @Schema(example = "/img/products/P6.jpg") private final String imageUrl;
    private final CategoryResponse category;

    public ProductResponse(Long id, String name, String description, BigDecimal price, int stock,
                           boolean available, boolean purchasable, String imageUrl,
                           CategoryResponse category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.available = available;
        this.purchasable = purchasable;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isAvailable() { return available; }
    public boolean isPurchasable() { return purchasable; }
    public String getImageUrl() { return imageUrl; }
    public CategoryResponse getCategory() { return category; }
}
