package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Mensaje del formulario de contacto")
public class ContactMessageRequest {
    @Schema(example = "Ana Pérez")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
    private String name;

    @Schema(example = "ana@example.com")
    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 150, message = "El correo admite hasta 150 caracteres")
    private String email;

    @Schema(example = "¿Hacen envíos a Pamplona?")
    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 1000, message = "El mensaje admite hasta 1000 caracteres")
    private String message;

    public ContactMessageRequest() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
