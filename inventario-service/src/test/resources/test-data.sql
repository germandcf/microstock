-- Eliminar datos existentes
DELETE FROM compras;
DELETE FROM inventario;
DELETE FROM productos;

-- Insertar productos de prueba
INSERT INTO productos (id, nombre, descripcion, precio) VALUES
(1, 'Producto de Prueba 1', 'Descripción de prueba 1', 100.00),
(2, 'Producto de Prueba 2', 'Descripción de prueba 2', 200.00);

-- Insertar inventario de prueba
INSERT INTO inventario (producto_id, cantidad) VALUES
(1, 10),
(2, 20);

-- Insertar compras de prueba
INSERT INTO compras (producto_id, cantidad, precio_total, fecha_compra) VALUES
(1, 1, 100.00, CURRENT_TIMESTAMP),
(2, 2, 400.00, CURRENT_TIMESTAMP);
