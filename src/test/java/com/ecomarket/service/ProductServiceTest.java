package com.ecomarket.service;

import com.ecomarket.dto.ProductRequest;
import com.ecomarket.dto.ProductResponse;
import com.ecomarket.entity.Category;
import com.ecomarket.entity.Product;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.InvalidFilterException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.CategoryRepository;
import com.ecomarket.repository.OrderItemRepository;
import com.ecomarket.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Pruebas sin Spring ni MySQL: verifican decisiones del servicio, no transacciones reales.
class ProductServiceTest {
    private ProductRepository products;
    private CategoryRepository categories;
    private OrderItemRepository orderItems;
    private ProductService service;

    @BeforeEach
    void prepare() {
        products = mock(ProductRepository.class);
        categories = mock(CategoryRepository.class);
        orderItems = mock(OrderItemRepository.class);
        service = new ProductService(products, categories, orderItems);
    }

    private ProductRequest validRequest() {
        ProductRequest request = new ProductRequest();
        request.setName("  Esponja de Luffa  ");
        request.setDescription("   ");
        request.setPrice(new BigDecimal("4.00"));
        request.setStock(10);
        request.setAvailable(false);
        request.setCategoryId(1L);
        return request;
    }

    private Product product(boolean available) {
        return new Product("Botella", null, new BigDecimal("24.99"), 0, available, null, new Category("Casa y Hogar"));
    }

    @Test
    void mapsInputIntoANewEntityWithAnExistingCategory() {
        when(categories.findById(1L)).thenReturn(Optional.of(new Category("Casa y Hogar")));
        when(products.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
        ProductResponse result = service.create(validRequest());
        assertNull(result.getId()); // En este test no hay MySQL que asigne un ID.
        assertEquals("Esponja de Luffa", result.getName());
        assertNull(result.getDescription()); // Solo espacios se guarda como null.
        assertEquals(10, result.getStock());
        assertFalse(result.isAvailable()); // false es válido; null no lo es.
        assertFalse(result.isPurchasable()); // No publicado: no se puede comprar.
        assertEquals("Casa y Hogar", result.getCategory().getName());
    }

    @Test
    void missingCategoryDoesNotSaveAProduct() {
        when(categories.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(validRequest()));
        verify(products, never()).save(any());
    }

    @Test
    void updatingAnAbsentIdNeverInserts() {
        when(products.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(999L, validRequest()));
        verify(products, never()).save(any());
        verifyNoInteractions(categories);
    }

    @Test
    void negativeMaxPriceNeverReachesTheRepository() {
        assertThrows(InvalidFilterException.class, () -> service.findProductsWithMaxPrice(new BigDecimal("-1")));
        verifyNoInteractions(products);
        when(products.findProductsWithMaxPrice(BigDecimal.ZERO)).thenReturn(List.of());
        assertTrue(service.findProductsWithMaxPrice(BigDecimal.ZERO).isEmpty()); // Cero sí es válido.
    }

    @Test
    void deletingAnAvailableProductIsAConflict() {
        when(products.findById(1L)).thenReturn(Optional.of(product(true)));
        assertThrows(BusinessConflictException.class, () -> service.delete(1L));
        verify(products, never()).delete(any(Product.class));
    }

    @Test
    void deletingAProductThatWasSoldIsAConflict() {
        when(products.findById(1L)).thenReturn(Optional.of(product(false)));
        when(orderItems.existsByProduct_Id(1L)).thenReturn(true);
        assertThrows(BusinessConflictException.class, () -> service.delete(1L));
        verify(products, never()).delete(any(Product.class));
    }

    @Test
    void deletesAnUnpublishedProductWithoutOrders() {
        Product product = product(false);
        when(products.findById(1L)).thenReturn(Optional.of(product));
        service.delete(1L);
        verify(products).delete(product);
    }

    @Test
    void deletingAnAbsentIdReturnsNotFound() {
        when(products.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(999L));
        verify(products, never()).delete(any(Product.class));
    }
}
