package edu.jhcp.springboot.ecomarket.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    // Columna opcional (NULL permitido), igual que description en el lab 1 de S04.
    @Column(length = 255)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean available;

    // Ruta de la imagen dentro de static/ (por ejemplo /img/products/P6.jpg).
    // name indica la columna real cuando no se llama igual que el atributo Java.
    @Column(name = "image_url", length = 255)
    private String imageUrl;

    // Muchos productos pertenecen a una categoría: N:1 desde este lado.
    // EAGER es el valor predeterminado de ManyToOne, aquí explícito para la introducción.
    // Carga la categoría para mostrarla en JSON; no es una regla universal de rendimiento.
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Product() {
        // Constructor para JPA, no para inyección de dependencias.
    }

    public Product(String name, String description, BigDecimal price, boolean available,
                   String imageUrl, Category category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public String getImageUrl() { return imageUrl; }
    public Category getCategory() { return category; }

    // Solo los datos editables tienen setter; el ID lo administra JPA.
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setCategory(Category category) { this.category = category; }
}
