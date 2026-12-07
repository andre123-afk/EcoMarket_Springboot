package edu.jhcp.springboot.ecomarket.repository;

import edu.jhcp.springboot.ecomarket.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data proporciona findAll, findById, save y delete sin implementar esta interfaz.
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // existsBy responde si hay al menos una coincidencia (lab 3 S04).
    // La tabla tiene UNIQUE(name): así respondemos 409 antes de que MySQL rechace el INSERT.
    boolean existsByName(String name);
}
