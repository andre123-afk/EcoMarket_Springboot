package edu.jhcp.springboot.ecomarket.dto;

// DTO de salida: lo que el cliente ve de una categoría. Sin anotaciones JPA.
public class CategoryResponse {
    private final Long id;
    private final String name;

    public CategoryResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
