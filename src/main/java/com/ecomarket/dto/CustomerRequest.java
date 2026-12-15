package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar un cliente. No incluye ID.")
public class CustomerRequest {
    @Schema(description = "Nombre completo", example = "Ana Pérez")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
    private String name;

    @Schema(description = "Correo único del cliente", example = "ana@example.com")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 150, message = "El correo admite hasta 150 caracteres")
    private String email;

    @Schema(description = "Teléfono (opcional)", example = "+57 300 123 4567")
    @Size(max = 30, message = "El teléfono admite hasta 30 caracteres")
    private String phone;

    @Schema(description = "Dirección (opcional)", example = "Calle 10 # 5-20, Cúcuta")
    @Size(max = 255, message = "La dirección admite hasta 255 caracteres")
    private String address;

    public CustomerRequest() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
