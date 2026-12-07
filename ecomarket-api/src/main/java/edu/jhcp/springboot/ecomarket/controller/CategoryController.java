package edu.jhcp.springboot.ecomarket.controller;

import edu.jhcp.springboot.ecomarket.dto.CategoryRequest;
import edu.jhcp.springboot.ecomarket.entity.Category;
import edu.jhcp.springboot.ecomarket.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/api/categories")
    public List<Category> findAll() {
        return categoryService.findAll();
    }

    // Lab 2 S04: consultar, crear y actualizar categorías.
    @GetMapping("/api/categories/{id}")
    public Category findById(@PathVariable("id") Long id) {
        return categoryService.findById(id);
    }

    @PostMapping("/api/categories")
    public ResponseEntity<Category> create(@RequestBody CategoryRequest request) {
        Category created = categoryService.create(request);
        return ResponseEntity.created(URI.create("/api/categories/" + created.getId())).body(created);
    }

    @PutMapping("/api/categories/{id}")
    public Category update(@PathVariable("id") Long id, @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    // Lab 3 S04: borrado protegido. 204 sin cuerpo cuando se completa.
    @DeleteMapping("/api/categories/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
