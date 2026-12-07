package edu.jhcp.springboot.ecomarket.dto;

import java.math.BigDecimal;

// S05: DTO de salida. Nunca devolvemos la entidad Product directamente.
public class ProductResponse {
    private final Long id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final boolean available;
    private final String imageUrl;
    private final CategoryResponse category;

    public ProductResponse(Long id, String name, String description, BigDecimal price,
                           boolean available, String imageUrl, CategoryResponse category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public String getImageUrl() { return imageUrl; }
    public CategoryResponse getCategory() { return category; }
}
