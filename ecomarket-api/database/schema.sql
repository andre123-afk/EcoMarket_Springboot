-- EcoMarket · MySQL 8.x. Ejecutar manualmente ANTES de data.sql.
-- No borra nada: IF NOT EXISTS no modifica tablas ya creadas.
CREATE DATABASE IF NOT EXISTS ecomarket
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecomarket;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(255) NULL,
    price DECIMAL(10,2) NOT NULL,
    available BOOLEAN NOT NULL,
    image_url VARCHAR(255) NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_products_category (category_id),
    CONSTRAINT chk_products_price CHECK (price > 0),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;
