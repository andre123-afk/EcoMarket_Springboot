package com.ecomarket;

import com.ecomarket.controller.ProductController;
import com.ecomarket.dto.CategoryResponse;
import com.ecomarket.dto.ProductRequest;
import com.ecomarket.dto.ProductResponse;
import com.ecomarket.exception.GlobalExceptionHandler;
import com.ecomarket.service.ProductService;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// MockMvc usa el validador real: verifica @Valid sin arrancar MySQL.
class ProductValidationTest {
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

    private String body(String name, String price, String stock, String available, String categoryId) {
        return "{\"name\":\"" + name + "\",\"price\":" + price + ",\"stock\":" + stock
                + ",\"available\":" + available + ",\"categoryId\":" + categoryId + "}";
    }

    @Test
    void rejectsInvalidNamesBeforeCallingService() throws Exception {
        for (String name : new String[]{"", "   ", "x".repeat(121)}) {
            mvc.perform(post("/api/products").contentType("application/json")
                .content(body(name, "10", "5", "true", "1"))).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void rejectsInvalidPricesBeforeCallingService() throws Exception {
        // En EcoMarket el precio debe ser mayor que cero.
        for (String price : new String[]{"null", "0", "-1", "1.001", "100000000"}) {
            mvc.perform(post("/api/products").contentType("application/json")
                .content(body("Prueba", price, "5", "true", "1"))).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void rejectsInvalidStockBeforeCallingService() throws Exception {
        for (String stock : new String[]{"null", "-1", "1000000"}) {
            mvc.perform(post("/api/products").contentType("application/json")
                .content(body("Prueba", "10", stock, "true", "1"))).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void rejectsMissingAvailabilityAndNonPositiveCategory() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json")
            .content(body("Prueba", "10", "5", "null", "1"))).andExpect(status().isBadRequest());
        for (String id : new String[]{"null", "0", "-1"}) {
            mvc.perform(post("/api/products").contentType("application/json")
                .content(body("Prueba", "10", "5", "true", id))).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void putAlsoValidatesTheEntireBody() throws Exception {
        mvc.perform(put("/api/products/1").contentType("application/json")
            .content("{\"price\":20}")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void acceptsZeroStockAndFalseAndSerializesOnlyTheResponseContract() throws Exception {
        var response = new ProductResponse(42L, "Prueba", null, new BigDecimal("10.00"), 0, false, false,
                null, new CategoryResponse(1L, "Casa y Hogar"));
        when(service.create(any(ProductRequest.class))).thenReturn(response);
        mvc.perform(post("/api/products").contentType("application/json")
            .content(body("Prueba", "10", "0", "false", "1")))
            .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/products/42"))
            .andExpect(jsonPath("$.id").value(42)).andExpect(jsonPath("$.available").value(false))
            .andExpect(jsonPath("$.stock").value(0)).andExpect(jsonPath("$.purchasable").value(false))
            .andExpect(jsonPath("$.category.id").value(1))
            .andExpect(jsonPath("$.categoryId").doesNotExist());
        verify(service).create(any(ProductRequest.class));
    }

    @Test
    void rejectsWrongMediaTypeAndMalformedJson() throws Exception {
        mvc.perform(post("/api/products").contentType("text/plain").content("{}"))
            .andExpect(status().isUnsupportedMediaType());
        mvc.perform(post("/api/products").contentType("application/json").content("{malformed"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
