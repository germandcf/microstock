-- Insertar productos si no existen
INSERT INTO producto (id, nombre, descripcion, precio, sku)
SELECT 1, 'Laptop Gamer Pro', 'Laptop de alto rendimiento para juegos', 1299.99, 'LP-GM-001'
WHERE NOT EXISTS (SELECT 1 FROM producto WHERE id = 1);

INSERT INTO producto (id, nombre, descripcion, precio, sku)
SELECT 2, 'Teclado Mecánico RGB', 'Teclado mecánico con iluminación RGB personalizable', 89.99, 'TC-MK-045'
WHERE NOT EXISTS (SELECT 1 FROM producto WHERE id = 2);

-- Insertar inventario si no existe
INSERT INTO inventario (id, producto_id, cantidad_disponible, cantidad_reservada, ubicacion)
SELECT 1, 1, 15, 0, 'BODEGA-A-12'
WHERE NOT EXISTS (SELECT 1 FROM inventario WHERE id = 1);

INSERT INTO inventario (id, producto_id, cantidad_disponible, cantidad_reservada, ubicacion)
SELECT 2, 2, 50, 5, 'BODEGA-B-07'
WHERE NOT EXISTS (SELECT 1 FROM inventario WHERE id = 2);
