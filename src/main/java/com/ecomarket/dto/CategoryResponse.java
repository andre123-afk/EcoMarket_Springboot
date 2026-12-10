package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoría del catálogo")
public class CategoryResponse {
    @Schema(example = "1") private final Long id;
    @Schema(example = "Casa y Hogar") private final String name;

    public CategoryResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
