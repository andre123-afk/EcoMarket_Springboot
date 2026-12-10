package com.ecomarket.service;

import com.ecomarket.dto.CategoryResponse;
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true) // Lecturas por defecto; las escrituras lo sobrescriben.
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // Reemplaza los filtros CSS de la página original: ahora filtra la base de datos.
    public List<ProductResponse> findProducts(Long categoryId) {
        if (categoryId == null) {
            return toResponses(productRepository.findAll(Sort.by("id")));
        }
        return toResponses(productRepository.findByCategory_IdOrderByIdAsc(categoryId));
    }

    public List<ProductResponse> findAvailableProducts() {
        return toResponses(productRepository.findAvailableProducts());
    }

    // Productos destacados de la página de inicio: los decide el servidor, no el HTML.
    public List<ProductResponse> findFeaturedProducts() {
        return toResponses(productRepository.findTop6ByAvailableTrueAndStockGreaterThanOrderByIdAsc(0));
    }

    public List<ProductResponse> findProductsWithMaxPrice(BigDecimal maxPrice) {
        // S07 lab 2: un precio máximo negativo es un error de entrada (cero sí es válido).
        if (maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidFilterException("El precio máximo no puede ser negativo.");
        }
        return toResponses(productRepository.findProductsWithMaxPrice(maxPrice));
    }

    public ProductResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional // Escritura: si algo falla, no queda nada a medias (rollback).
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.getCategoryId());
        // Transformación manual DTO -> entidad. No confiamos en una categoría enviada como objeto.
        Product product = new Product(request.getName().trim(), clean(request.getDescription()),
                request.getPrice(), request.getStock(), request.getAvailable(),
                clean(request.getImageUrl()), category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        // Un PUT sobre un ID inexistente responde 404; no crea otra fila.
        Product product = findEntity(id);
        Category category = findCategory(request.getCategoryId());
        product.setName(request.getName().trim());
        product.setDescription(clean(request.getDescription()));
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setAvailable(request.getAvailable());
        product.setImageUrl(clean(request.getImageUrl()));
        product.setCategory(category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findEntity(id);
        // Regla de la S07: primero retirarlo de la venta (available=false), luego eliminarlo.
        if (product.isAvailable()) {
            throw new BusinessConflictException(
                    "Antes de eliminar el producto, desmárcalo como disponible (available=false).");
        }
        // Un producto vendido forma parte del historial de pedidos: no se puede borrar.
        if (orderItemRepository.existsByProduct_Id(id)) {
            throw new BusinessConflictException(
                    "El producto aparece en pedidos y no se puede eliminar. Déjalo como no disponible.");
        }
        productRepository.delete(product);
    }

    private Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
    }

    // Textos opcionales: vacío o solo espacios se guarda como null.
    private String clean(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }

    // Conversión entidad -> DTO dentro de la transacción: ninguna entidad sale al controller.
    private ProductResponse toResponse(Product product) {
        Category category = product.getCategory();
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStock(), product.isAvailable(), product.isPurchasable(),
                product.getImageUrl(), new CategoryResponse(category.getId(), category.getName()));
    }

    private List<ProductResponse> toResponses(List<Product> products) {
        List<ProductResponse> responses = new ArrayList<>();
        for (Product product : products) {
            responses.add(toResponse(product));
        }
        return responses;
    }
}
