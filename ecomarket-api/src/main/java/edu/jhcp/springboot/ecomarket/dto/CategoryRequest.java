package edu.jhcp.springboot.ecomarket.dto;

// Lab 2 S04: DTO de entrada para categorías, siguiendo ProductRequest.
// No incluye id, @Entity ni @Service.
public class CategoryRequest {
    private String name;

    public CategoryRequest() {
        // El convertidor JSON puede crear el objeto y completar sus propiedades.
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
