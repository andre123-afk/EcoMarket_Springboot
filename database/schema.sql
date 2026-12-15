-- MySQL 8.x. Ejecutar manualmente antes de data.sql.
-- No borra bases ni tablas. IF NOT EXISTS no migra tablas previamente creadas.
-- =====================================================================================
-- MODELO DE DATOS DE ECOMARKET
--
--  categories                      products
--  ┌──────────────────┐ 1      N ┌──────────────────────┐
--  │ PK id            │◄─────────│ PK id                │
--  │    name          │          │    name, description │
--  └──────────────────┘          │    price, stock      │
--                                │    available         │
--                                │    image_url         │
--                                │ FK category_id       │
--                                └──────────▲───────────┘
--                                           │ 1
--  orders                                   │ N
--  ┌──────────────────────┐ 1      N ┌──────┴───────────────┐
--  │ PK id                │◄─────────│ PK id                │  order_items
--  │    customer_name     │          │ FK order_id          │
--  │    customer_email    │          │ FK product_id        │
--  │    customer_phone    │          │    quantity          │
--  │    shipping_address  │          │    unit_price        │
--  │    status            │          │    subtotal          │
--  │    subtotal          │          └──────────────────────┘
--  │    shipping_cost     │
--  │    total, created_at │
--  └──────────▲───────────┘
--             │ 1
--             │ 1   (un pedido tiene como máximo un pago)
--  ┌──────────┴───────────┐          ┌──────────────────────┐
--  │ PK id                │ payments │ PK id                │  contact_messages
--  │ FK order_id          │          │    name, email       │  (independiente:
--  │    method, status    │          │    message           │   formulario de
--  │    amount, reference │          │    created_at        │   Contacto)
--  │    paid_at           │          └──────────────────────┘
--  └──────────────────────┘
--
-- Relaciones
--   categories 1 ── N products     Una categoría agrupa muchos productos.
--   orders     1 ── N order_items  Un pedido tiene una o varias líneas.
--   products   1 ── N order_items  Un producto puede aparecer en muchos pedidos.
--   orders     1 ── 1 payments     Un pedido se paga una sola vez.
--   (orders N ── M products se resuelve con la tabla intermedia order_items.)
--
-- Reglas
--   · Las valida Spring Boot (DTO con @Valid y servicios): precio > 0, stock >= 0,
--     cantidad 1-99, nombre de categoría sin repetir, un solo pago por pedido.
--   · MySQL protege las relaciones: ON DELETE RESTRICT impide borrar una categoría
--     con productos o un producto que aparece en algún pedido.
--   · order_items.unit_price COPIA el precio al comprar: si luego cambia el precio
--     del producto, los pedidos antiguos conservan lo que realmente se cobró.
--
-- Estados (texto VARCHAR; OrderService valida los valores permitidos)
--   orders.status    PENDIENTE → PAGADO → ENVIADO → ENTREGADO
--                    PENDIENTE / PAGADO → CANCELADO (devuelve el stock)
--   payments.method  TARJETA, PSE, NEQUI, CONTRA_ENTREGA (pago simulado)
--   payments.status  APROBADO, REEMBOLSADO
-- =====================================================================================

CREATE DATABASE IF NOT EXISTS ecomarket
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecomarket;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(255) NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    available BOOLEAN NOT NULL,
    image_url VARCHAR(255) NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_products_category (category_id),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    shipping_address VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    shipping_cost DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_orders_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_order_items_order (order_id),
    INDEX idx_order_items_product (product_id),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    reference VARCHAR(40) NOT NULL,
    paid_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_payments_order (order_id),
    CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS contact_messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NULL,
    address VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_clientes_email (email)
) ENGINE=InnoDB;
