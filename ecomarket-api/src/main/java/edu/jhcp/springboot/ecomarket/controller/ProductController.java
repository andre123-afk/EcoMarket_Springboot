package edu.jhcp.springboot.ecomarket.controller;

import edu.jhcp.springboot.ecomarket.dto.ProductRequest;
import edu.jhcp.springboot.ecomarket.entity.Product;
import edu.jhcp.springboot.ecomarket.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> findProducts(@RequestParam(name = "categoryId", required = false) Long categoryId) {
        return productService.findProducts(categoryId);
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable("id") Long id) {
        return productService.findById(id);
    }

    @GetMapping("/available")
    public List<Product> findAvailableProducts() {
        return productService.findAvailableProducts();
    }

    @GetMapping("/by-price")
    public List<Product> findProductsWithMaxPrice(@RequestParam("maxPrice") BigDecimal maxPrice) {
        return productService.findProductsWithMaxPrice(maxPrice);
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody ProductRequest request) {
        // @RequestBody convierte el JSON en el DTO. El servicio decide cómo persistirlo.
        Product created = productService.create(request);
        // 201 Created y Location indican dónde consultar el recurso recién creado.
        return ResponseEntity.created(URI.create("/api/products/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable("id") Long id, @RequestBody ProductRequest request) {
        // URL: qué producto. Body: todos sus nuevos datos editables.
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build(); // 204 no lleva JSON.
    }
}
