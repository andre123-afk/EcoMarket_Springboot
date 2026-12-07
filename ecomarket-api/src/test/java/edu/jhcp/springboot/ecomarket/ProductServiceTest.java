package edu.jhcp.springboot.ecomarket;

import edu.jhcp.springboot.ecomarket.dto.ProductRequest;
import edu.jhcp.springboot.ecomarket.entity.Category;
import edu.jhcp.springboot.ecomarket.entity.Product;
import edu.jhcp.springboot.ecomarket.repository.CategoryRepository;
import edu.jhcp.springboot.ecomarket.repository.ProductRepository;
import edu.jhcp.springboot.ecomarket.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Pruebas sin Spring ni MySQL (como en S04): verifican decisiones del servicio, no transacciones reales.
class ProductServiceTest {
    private ProductRepository products;
    private CategoryRepository categories;
    private ProductService service;

    @BeforeEach
    void prepare() {
        products = mock(ProductRepository.class);
        categories = mock(CategoryRepository.class);
        service = new ProductService(products, categories);
    }

    private ProductRequest validRequest() {
        ProductRequest request = new ProductRequest();
        request.setName("  Esponja de Luffa  ");
        request.setDescription("   ");
        request.setPrice(new BigDecimal("4.00"));
        request.setAvailable(false);
        request.setCategoryId(1L);
        return request;
    }

    @Test
    void mapsInputIntoANewEntityWithAnExistingCategory() {
        Category category = new Category("Casa y Hogar");
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(products.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
        Product result = service.create(validRequest());
        assertNull(result.getId()); // En este test no hay MySQL que asigne un ID.
        assertEquals("Esponja de Luffa", result.getName());
        assertNull(result.getDescription()); // Solo espacios se guarda como null.
        assertEquals(new BigDecimal("4.00"), result.getPrice());
        assertFalse(result.isAvailable()); // false es válido; null no lo es.
        assertSame(category, result.getCategory());
    }

    @Test
    void rejectsInvalidFieldsBeforeAccessingRepositories() {
        ProductRequest request = validRequest();
        request.setName(" ");
        assertBadRequest(request);
        request = validRequest();
        request.setAvailable(null);
        assertBadRequest(request);
        request = validRequest();
        request.setCategoryId(null);
        assertBadRequest(request);
        for (String price : new String[]{"0", "-1", "1.001", "100000000"}) {
            request = validRequest();
            request.setPrice(new BigDecimal(price));
            assertBadRequest(request);
        }
        verifyNoInteractions(products, categories);
    }

    private void assertBadRequest(ProductRequest request) {
        var error = assertThrows(ResponseStatusException.class, () -> service.create(request));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void missingCategoryDoesNotSaveAProduct() {
        when(categories.findById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.create(validRequest()));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verifyNoInteractions(products);
    }

    @Test
    void updatingAnAbsentIdNeverInserts() {
        when(products.findById(999L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.update(999L, validRequest()));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(products, never()).save(any());
        verifyNoInteractions(categories);
    }

    @Test
    void deletingAnAbsentIdReturnsNotFound() {
        when(products.findById(999L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.delete(999L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(products, never()).delete(any(Product.class));
    }
}
