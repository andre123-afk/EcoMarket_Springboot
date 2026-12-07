package edu.jhcp.springboot.ecomarket.dto;

import java.math.BigDecimal;

// DTO = Data Transfer Object: transporta la entrada HTTP, no representa una tabla.
// Sin @Entity ni @Service. No incluye id: el cliente no elige la identidad del producto.
public class ProductRequest {
    private String name;
    private String description;
    private BigDecimal price;
    // Boolean permite distinguir "false" de un campo omitido (null).
    private Boolean available;
    private String imageUrl;
    // Recibimos solo el ID; el servicio buscará una Category existente.
    private Long categoryId;

    public ProductRequest() {
        // El convertidor JSON puede crear el objeto y completar sus propiedades.
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
