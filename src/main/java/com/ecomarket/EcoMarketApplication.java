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
 * Requisitos: MySQL encendido (database/schema.sql + database/data.sql ejecutados)
 * y esta clase en ejecución.
 *
 * PÁGINAS
 *   Inicio (destacados) ....... http://localhost:8081/
 *   Catálogo con filtros ...... http://localhost:8081/views/productos.html
 *   Carrito y compra .......... http://localhost:8081/views/carrito.html
 *   Detalle de pedido ......... http://localhost:8081/views/pedido.html?id=1
 *   Contacto (guarda mensaje) . http://localhost:8081/views/contacto.html
 *   Panel admin ............... http://localhost:8081/views/admin.html
 *
 * DOCUMENTACIÓN (S06)
 *   Swagger UI ................ http://localhost:8081/swagger-ui.html
 *   OpenAPI en JSON ........... http://localhost:8081/v3/api-docs
 *
 * PRODUCTOS (JSON)
 *   Todos ..................... http://localhost:8081/api/products
 *   Casa y Hogar (1) .......... http://localhost:8081/api/products?categoryId=1
 *   Moda Sostenible (2) ....... http://localhost:8081/api/products?categoryId=2
 *   Cuidado Personal (3) ...... http://localhost:8081/api/products?categoryId=3
 *   Alimentos Orgánicos (4) ... http://localhost:8081/api/products?categoryId=4
 *   Solo en stock (JPQL) ...... http://localhost:8081/api/products/available
 *   Destacados (derivada) ..... http://localhost:8081/api/products/featured
 *   Precio máximo 10 (nativa) . http://localhost:8081/api/products/by-price?maxPrice=10
 *   Precio máximo 0 (vacío) ... http://localhost:8081/api/products/by-price?maxPrice=0
 *   Un producto ............... http://localhost:8081/api/products/1
 *
 * CATEGORÍAS, PEDIDOS Y MENSAJES (JSON)
 *   Categorías ................ http://localhost:8081/api/categories
 *   Pedidos ................... http://localhost:8081/api/orders
 *   Pedidos pagados ........... http://localhost:8081/api/orders?status=PAGADO
 *   Un pedido ................. http://localhost:8081/api/orders/1
 *   Mensajes de contacto ...... http://localhost:8081/api/messages
 *
 * DATOS DE LA TIENDA (S01-S02)
 *   http://localhost:8081/api/welcome
 *   http://localhost:8081/api/store
 *   http://localhost:8081/api/contact
 *   http://localhost:8081/api/schedule
 *
 * CASOS DE ERROR (respuesta ProblemDetail, S07)
 *   404 producto inexistente .. http://localhost:8081/api/products/999
 *   404 categoría inexistente . http://localhost:8081/api/categories/99
 *   404 pedido inexistente .... http://localhost:8081/api/orders/999
 *   400 precio negativo ....... http://localhost:8081/api/products/by-price?maxPrice=-1
 *   400 falta maxPrice ........ http://localhost:8081/api/products/by-price
 *   400 precio no numérico .... http://localhost:8081/api/products/by-price?maxPrice=abc
 *   400 ID no numérico ........ http://localhost:8081/api/products/abc
 *   400 estado desconocido .... http://localhost:8081/api/orders?status=VOLANDO
 *   200 y [] (sin resultados) . http://localhost:8081/api/products?categoryId=99
 *
 * POST, PUT y DELETE (carrito, pedidos, pagos, CRUD) se prueban desde las páginas,
 * desde Swagger UI ("Try it out") o con ecomarket.postman_collection.json.
 * Flujo de compra: POST /api/cart/quote -> POST /api/orders -> POST /api/orders/{id}/payment
 *                  -> PUT /api/orders/{id}/status (ENVIADO -> ENTREGADO, o CANCELADO).
 * ===========================================================
 */

