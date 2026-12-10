-- EcoMarket · datos iniciales (los 12 productos del sitio original, con stock).
-- Los pedidos, pagos y mensajes se crean desde la tienda; no hay datos semilla para ellos.
-- Ejecutar DESPUÉS de schema.sql. Repetirlo no duplica filas.
USE ecomarket;
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO categories (id, name)
SELECT 1, 'Casa y Hogar' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = 1);
INSERT INTO categories (id, name)
SELECT 2, 'Moda Sostenible' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = 2);
INSERT INTO categories (id, name)
SELECT 3, 'Cuidado Personal' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = 3);
INSERT INTO categories (id, name)
SELECT 4, 'Alimentos Orgánicos' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = 4);

INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 1, 'Botella Térmica Inox', 'Mantiene tus bebidas frías 24 h y calientes 12 h. Reduce el plástico.', 24.99, 25, TRUE, '/img/products/P6.jpg', 1
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 1);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 2, 'Pack 3 Bolsas Algodón', 'Tres bolsas de algodón orgánico para tus compras a granel.', 12.50, 25, TRUE, '/img/products/imagen2.jpg', 1
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 2);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 3, 'Cepillos Dentales Bambú', 'Mango de bambú biodegradable, cerdas libres de BPA.', 6.20, 25, TRUE, '/img/products/P6.webp', 3
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 3);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 4, 'Esponja de Luffa Natural', 'Esponja vegetal 100 % biodegradable para platos o cuidado corporal.', 4.00, 25, TRUE, '/img/products/img6.jpg', 1
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 4);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 5, 'Champú Sólido de Avena', 'Champú en barra sin envase plástico, ideal para cabello sensible.', 8.90, 25, TRUE, '/img/products/P1.avif', 3
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 5);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 6, 'Café Orgánico de Origen', 'Café de cultivo orgánico y comercio justo.', 14.50, 25, TRUE, '/img/products/P4.webp', 4
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 6);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 7, 'Camiseta Básica Algodón', 'Camiseta de algodón orgánico, teñido sin químicos agresivos.', 22.00, 25, TRUE, '/img/products/P3.webp', 2
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 7);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 8, 'Set de Cubiertos reutilizables', 'Cubiertos de madera con estuche para llevar a todas partes.', 9.99, 25, TRUE, '/img/products/P9.png', 1
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 8);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 9, 'Desodorante de Coco Natural', 'Desodorante natural en frasco de vidrio reutilizable.', 7.50, 0, FALSE, '/img/products/P10.jpg', 3
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 9);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 10, 'Bolso reciclado', 'Bolso fabricado con materiales reciclados.', 18.00, 0, FALSE, '/img/products/P8.jpeg', 1
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 10);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 11, 'Miel Silvestre Orgánica', 'Miel pura de apicultores locales.', 11.00, 0, FALSE, '/img/products/P11.png', 4
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 11);
INSERT INTO products (id, name, description, price, stock, available, image_url, category_id)
SELECT 12, 'Gorra de Poliéster Reciclado', 'Gorra hecha con botellas plásticas recicladas.', 19.99, 0, FALSE, '/img/products/P12.jpeg', 2
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 12);

COMMIT;
