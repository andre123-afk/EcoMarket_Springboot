package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ProblemDetail;
import java.util.List;
import java.util.Map;

// S07: extensión del formato estándar ProblemDetail que añade errores por campo.
@Schema(description = "Problema de validación con mensajes agrupados por campo")
public class ValidationProblemDetail extends ProblemDetail {
    private final Map<String, List<String>> errors;

    public ValidationProblemDetail(ProblemDetail problem, Map<String, List<String>> errors) {
        super(problem); // Copia type, title, status, detail e instance.
        this.errors = errors;
    }

    @Schema(description = "Campo del DTO y lista de mensajes; no incluye los valores rechazados")
    public Map<String, List<String>> getErrors() { return errors; }
}
