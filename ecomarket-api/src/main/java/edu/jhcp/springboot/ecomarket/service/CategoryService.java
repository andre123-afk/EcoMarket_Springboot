package edu.jhcp.springboot.ecomarket.service;

import edu.jhcp.springboot.ecomarket.dto.CategoryRequest;
import edu.jhcp.springboot.ecomarket.entity.Category;
import edu.jhcp.springboot.ecomarket.repository.CategoryRepository;
import edu.jhcp.springboot.ecomarket.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Labs 2 y 3 de S04: CRUD de categorías con borrado protegido.
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // Inyección por constructor de ambos repositorios (lab 3 S04).
    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    @Transactional
    public Category create(CategoryRequest request) {
        validateRequest(request);
        String name = request.getName().trim();
        if (categoryRepository.existsByName(name)) {
            // 409: la petición es correcta, pero choca con los datos actuales.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
        }
        // MySQL genera el ID.
        return categoryRepository.save(new Category(name));
    }

    @Transactional
    public Category update(Long id, CategoryRequest request) {
        validateRequest(request);
        // Primero buscamos el ID: si no existe, 404 y no se crea otra fila.
        Category category = findById(id);
        category.setName(request.getName().trim());
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        // La FK es RESTRICT: no se puede borrar una categoría que todavía tiene productos.
        if (productRepository.existsByCategory_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La categoría tiene productos; muévelos o elimínalos primero");
        }
        categoryRepository.delete(category);
    }

    private void validateRequest(CategoryRequest request) {
        // Comprobación explícita, igual que validateRequest de productos en S04.
        if (request == null || request.getName() == null || request.getName().isBlank()
                || request.getName().trim().length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre obligatorio, máximo 80 caracteres");
        }
    }
}
