package com.ecomarket;

import com.ecomarket.controller.ProductController;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.GlobalExceptionHandler;
import com.ecomarket.exception.InvalidFilterException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.math.BigDecimal;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Simular un fallo aquí no incorpora ninguna ruta de fallo a la aplicación.
class GlobalExceptionHandlerTest {
    private ProductService service;
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void prepare() {
        service = mock(ProductService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new ProductController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @AfterEach
    void closeValidator() { validator.close(); }

    @Test
    void translatesMissingResourceToProblemDetail() throws Exception {
        when(service.findById(999L)).thenThrow(new ResourceNotFoundException("Producto no encontrado"));
        mvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Producto no encontrado"))
                .andExpect(jsonPath("$.instance").value(startsWith("urn:uuid:")))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void translatesBusinessConflictWithoutReturningAProduct() throws Exception {
        doThrow(new BusinessConflictException("Primero desactiva el producto")).when(service).delete(1L);
        mvc.perform(delete("/api/products/1")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Primero desactiva el producto"))
                .andExpect(jsonPath("$.id").doesNotExist());
    }

    @Test
    void translatesInvalidFilterTo400() throws Exception {
        // Lab 2 de la S07: precio máximo negativo.
        when(service.findProductsWithMaxPrice(new BigDecimal("-1")))
                .thenThrow(new InvalidFilterException("El precio máximo no puede ser negativo."));
        mvc.perform(get("/api/products/by-price").param("maxPrice", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Petición inválida"))
                .andExpect(jsonPath("$.detail").value("El precio máximo no puede ser negativo."));
    }

    @Test
    void returnsFieldMessagesWithoutRejectedValues() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json")
                .content("{\"name\":\"\",\"price\":-1,\"stock\":5,\"available\":true,\"categoryId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.errors.name", hasItem("El nombre es obligatorio")))
                .andExpect(jsonPath("$.errors.price", hasItem("El precio debe ser mayor que cero")))
                .andExpect(jsonPath("$.errors.available").doesNotExist())
                .andExpect(content().string(not(containsString("rejectedValue"))));
        verifyNoInteractions(service);
    }

    @Test
    void sanitizesMalformedJsonTypeMismatchAndMissingQuery() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json").content("{secret-marker"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("secret-marker"))))
                .andExpect(content().string(not(containsString("Exception"))));
        mvc.perform(get("/api/products/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Un parámetro de ruta o consulta tiene un tipo inválido."));
        mvc.perform(get("/api/products/by-price")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Falta un parámetro de consulta obligatorio."));
        verifyNoInteractions(service);
    }

    @Test
    void preservesFrameworkStatusesAndAllowHeader() throws Exception {
        mvc.perform(patch("/api/products/1").contentType("application/json").content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("PUT")))
                .andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/products").contentType("text/plain").content("secret-marker"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(content().string(not(containsString("secret-marker"))));
    }

    @Test
    void hidesUnexpectedFailureAndAssignsAnOccurrenceReference() throws Exception {
        when(service.findById(1L)).thenThrow(new IllegalStateException("SQL internal-secret-marker"));
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("No se pudo completar la operación. Intenta nuevamente."))
                .andExpect(jsonPath("$.instance").value(startsWith("urn:uuid:")))
                .andExpect(content().string(not(containsString("internal-secret-marker"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}
