package com.ecomarket.service;

import com.ecomarket.dto.CategoryRequest;
import com.ecomarket.dto.CategoryResponse;
import com.ecomarket.entity.Category;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.CategoryRepository;
import com.ecomarket.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<CategoryResponse> findAll() {
        List<CategoryResponse> responses = new ArrayList<>();
        for (Category category : categoryRepository.findAll(Sort.by("id"))) {
            responses.add(toResponse(category));
        }
        return responses;
    }

    public CategoryResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByName(name)) {
            throw new BusinessConflictException("Ya existe una categoría con ese nombre.");
        }
        return toResponse(categoryRepository.save(new Category(name)));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntity(id);
        String name = request.getName().trim();
        // Solo es conflicto si el nombre nuevo pertenece a OTRA categoría.
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByName(name)) {
            throw new BusinessConflictException("Ya existe una categoría con ese nombre.");
        }
        category.setName(name);
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = findEntity(id);
        // La FK es RESTRICT: no se puede borrar una categoría que todavía tiene productos.
        if (productRepository.existsByCategory_Id(id)) {
            throw new BusinessConflictException(
                    "La categoría tiene productos; muévelos a otra categoría o elimínalos primero.");
        }
        categoryRepository.delete(category);
    }

    private Category findEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
