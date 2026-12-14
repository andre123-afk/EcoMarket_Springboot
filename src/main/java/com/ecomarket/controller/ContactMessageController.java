package com.ecomarket.controller;

import com.ecomarket.dto.ContactMessageRequest;
import com.ecomarket.dto.ContactMessageResponse;
import com.ecomarket.dto.ValidationProblemDetail;
import com.ecomarket.service.ContactMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Mensajes de contacto", description = "Formulario de la página Contacto")
public class ContactMessageController {
    private final ContactMessageService contactMessageService;

    public ContactMessageController(ContactMessageService contactMessageService) {
        this.contactMessageService = contactMessageService;
    }

    @PostMapping
    @Operation(summary = "Enviar un mensaje")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Mensaje guardado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Campos inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ValidationProblemDetail.class)))
    })
    public ResponseEntity<ContactMessageResponse> create(@Valid @RequestBody ContactMessageRequest request) {
        ContactMessageResponse created = contactMessageService.create(request);
        return ResponseEntity.created(URI.create("/api/messages/" + created.getId())).body(created);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mensajes", description = "Más recientes primero (panel admin).")
    @ApiResponses({
        @ApiResponse(responseCode = "401", description = "Autenticación requerida",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<ContactMessageResponse> findAll() {
        return contactMessageService.findAll();
    }
}
