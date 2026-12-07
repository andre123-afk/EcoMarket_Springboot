package com.ecomarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// S01: @SpringBootApplication activa la configuración automática y el escaneo de componentes
// en este paquete y sus subpaquetes (controller, service, repository, entity, dto).
@SpringBootApplication
public class EcoMarketApplication {

    public static void main(String[] args) {
        // Arranca el ApplicationContext y el servidor web embebido (puerto 8081, ver application.properties).
        SpringApplication.run(EcoMarketApplication.class, args);
    }
}






















/*
 * ===================== LINKS DE PRUEBA =====================
 * Requisitos: MySQL encendido (schema.sql + data.sql ejecutados) y esta clase en ejecución.
 *
 * PÁGINAS
 *   Inicio .................... http://localhost:8081/
 *   Catálogo con filtros ...... http://localhost:8081/views/productos.html
 *   Panel admin (CRUD) ........ http://localhost:8081/views/admin.html
 *
 * PRODUCTOS (JSON)
 *   Todos ..................... http://localhost:8081/api/products
 *   Casa y Hogar (1) .......... http://localhost:8081/api/products?categoryId=1
 *   Moda Sostenible (2) ....... http://localhost:8081/api/products?categoryId=2
 *   Cuidado Personal (3) ...... http://localhost:8081/api/products?categoryId=3
 *   Alimentos Orgánicos (4) ... http://localhost:8081/api/products?categoryId=4
 *   Solo en stock (JPQL) ...... http://localhost:8081/api/products/available
 *   Precio máximo 10 (nativa) . http://localhost:8081/api/products/by-price?maxPrice=10
 *   Precio máximo 25 (nativa) . http://localhost:8081/api/products/by-price?maxPrice=25
 *   Un producto ............... http://localhost:8081/api/products/1
 *
 * CATEGORÍAS (JSON)
 *   Todas ..................... http://localhost:8081/api/categories
 *   Una categoría ............. http://localhost:8081/api/categories/3
 *
 * DATOS DE LA TIENDA (S01-S02)
 *   http://localhost:8081/api/welcome
 *   http://localhost:8081/api/store
 *   http://localhost:8081/api/contact
 *   http://localhost:8081/api/schedule
 *
 * CASOS DE ERROR
 *   404 producto inexistente .. http://localhost:8081/api/products/999
 *   404 categoría inexistente . http://localhost:8081/api/categories/99
 *   400 falta maxPrice ........ http://localhost:8081/api/products/by-price
 *   400 precio no numérico .... http://localhost:8081/api/products/by-price?maxPrice=abc
 *   400 ID no numérico ........ http://localhost:8081/api/products/abc
 *   200 y [] (sin resultados) . http://localhost:8081/api/products?categoryId=99
 *
 * POST, PUT y DELETE se prueban desde el panel admin o con ecomarket.postman_collection.json.
 * ===========================================================
 */

