-- Script para insertar datos de ejemplo en la base de datos de inventario
-- Este script se debe ejecutar manualmente para poblar la base de datos con datos iniciales

-- Insertar productos de ejemplo
INSERT INTO producto (nombre, descripcion, precio) VALUES
('Laptop Gamer Pro', 'Laptop de alto rendimiento para juegos', 1299.99),
('Teclado Mecánico RGB', 'Teclado mecánico con iluminación RGB personalizable', 89.99),
('Mouse Inalámbrico Pro', 'Mouse gaming con sensor de alta precisión', 59.99),
('Monitor 27" 4K', 'Monitor 4K con HDR y tiempo de respuesta de 1ms', 449.99),
('Auriculares Gaming', 'Auriculares con cancelación de ruido y sonido envolvente', 129.99);

-- Insertar registros de inventario para los productos
INSERT INTO inventario (id, producto_id, cantidad ) VALUES
(1, 1, 15),
(2, 2, 50),
(3, 3, 75),
(4, 4, 20),
(5, 5, 40);

-- Insertar algunas compras de ejemplo
INSERT INTO compra (producto_id, cantidad, precio_total, fecha_compra) VALUES
(1, 2, 2599.98, NOW()),
(2, 5, 449.95, NOW() - INTERVAL 1 DAY),
(3, 10, 599.90, NOW() - INTERVAL 2 DAY),
(1, 1, 1299.99, NOW() - INTERVAL 3 DAY),
(4, 3, 1349.97, NOW() - INTERVAL 5 DAY);