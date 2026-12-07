package edu.jhcp.springboot.ecomarket;

import edu.jhcp.springboot.ecomarket.controller.ProductController;
import edu.jhcp.springboot.ecomarket.entity.Category;
import edu.jhcp.springboot.ecomarket.entity.Product;
import edu.jhcp.springboot.ecomarket.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Prueba HTTP aislada (como en S03): el servicio simulado NO verifica JPA ni MySQL.
class ProductControllerTest {
    private ProductService service;
    private MockMvc mvc;
    private Product product;

    @BeforeEach
    void prepare() {
        service = mock(ProductService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ProductController(service)).build();
        product = new Product("Botella Térmica Inox", "Acero", new BigDecimal("24.99"), true,
                "/img/products/P6.jpg", new Category("Casa y Hogar"));
    }

    @Test
    void listsProductsAndSerializesTheirCategory() throws Exception {
        when(service.findProducts(null)).thenReturn(List.of(product));
        mvc.perform(get("/api/products")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Botella Térmica Inox"))
            .andExpect(jsonPath("$[0].price").value(24.99))
            .andExpect(jsonPath("$[0].available").value(true))
            .andExpect(jsonPath("$[0].category.name").value("Casa y Hogar"));
    }

    @Test
    void passesCategoryParameterAndReturnsEmptyList() throws Exception {
        when(service.findProducts(2L)).thenReturn(List.of());
        mvc.perform(get("/api/products").param("categoryId", "2"))
            .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(service).findProducts(2L);
    }

    @Test
    void returns404ForMissingProduct() throws Exception {
        when(service.findById(999L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        mvc.perform(get("/api/products/999")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsNonNumericParametersBeforeCallingService() throws Exception {
        mvc.perform(get("/api/products/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("categoryId", "abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void routesAvailableProducts() throws Exception {
        when(service.findAvailableProducts()).thenReturn(List.of(product));
        mvc.perform(get("/api/products/available")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    void bindsDecimalPriceAndReturnsProducts() throws Exception {
        when(service.findProductsWithMaxPrice(new BigDecimal("24.99"))).thenReturn(List.of(product));
        mvc.perform(get("/api/products/by-price").param("maxPrice", "24.99"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Botella Térmica Inox"));
        verify(service).findProductsWithMaxPrice(new BigDecimal("24.99"));
    }

    @Test
    void rejectsMissingOrInvalidPrice() throws Exception {
        mvc.perform(get("/api/products/by-price")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/by-price").param("maxPrice", "abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/products/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);
    }
}
