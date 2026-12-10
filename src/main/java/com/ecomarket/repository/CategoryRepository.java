package com.ecomarket.repository;

import com.ecomarket.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data proporciona findAll, findById, save y delete sin implementar esta interfaz.
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // existsBy responde si hay al menos una coincidencia (lab 3 S04).
    // Nombre repetido: CategoryService responde 409 antes de guardar.
    boolean existsByName(String name);
}
