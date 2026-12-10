package com.ecomarket.repository;

import com.ecomarket.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

// Spring Data crea la implementación y la registra como bean.
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Consulta derivada: category.id es una propiedad anidada. El guion bajo separa ambos niveles.
    List<Product> findByCategory_IdOrderByIdAsc(Long categoryId);

    // existsBy responde si hay al menos un producto de esa categoría.
    boolean existsByCategory_Id(Long categoryId);

    // Consulta derivada con límite: los 6 primeros productos publicados y con stock (página de inicio).
    List<Product> findTop6ByAvailableTrueAndStockGreaterThanOrderByIdAsc(int minimumStock);

    // JPQL usa la entidad Product y sus atributos Java, no la tabla products.
    // "Disponible" = publicado y con al menos una unidad.
    @Query("SELECT p FROM Product p WHERE p.available = true AND p.stock > 0 ORDER BY p.id")
    List<Product> findAvailableProducts();

    // SQL nativo usa tablas y columnas reales. Incluimos todas las columnas de Product.
    // @Param conecta el argumento con :maxPrice; no concatenamos valores en el SQL.
    @Query(value = "SELECT p.id, p.name, p.description, p.price, p.stock, p.available, p.image_url, p.category_id "
            + "FROM products p WHERE p.price <= :maxPrice ORDER BY p.id", nativeQuery = true)
    List<Product> findProductsWithMaxPrice(@Param("maxPrice") BigDecimal maxPrice);
}
