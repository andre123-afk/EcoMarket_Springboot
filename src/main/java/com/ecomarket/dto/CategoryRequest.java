package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o renombrar una categoría. No incluye ID.")
public class CategoryRequest {
    @Schema(description = "Nombre único de la categoría", example = "Jardinería")
    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(max = 80, message = "El nombre admite hasta 80 caracteres")
    private String name;

    public CategoryRequest() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
