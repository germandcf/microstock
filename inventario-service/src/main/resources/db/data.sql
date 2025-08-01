-- Datos iniciales para la base de datos

-- Insertar productos de ejemplo
MERGE INTO producto (id, codigo, nombre, descripcion, precio) KEY(id) VALUES
(1, 'PROD-001', 'Laptop HP EliteBook', 'Laptop de 14 pulgadas, 16GB RAM, 512GB SSD', 1200.00);

MERGE INTO producto (id, codigo, nombre, descripcion, precio) KEY(id) VALUES
(2, 'PROD-002', 'Teclado Mecánico', 'Teclado mecánico RGB, switches azules', 89.99);

MERGE INTO producto (id, codigo, nombre, descripcion, precio) KEY(id) VALUES
(3, 'PROD-003', 'Ratón Inalámbrico', 'Ratón óptico inalámbrico, 2400 DPI', 29.99);

MERGE INTO producto (id, codigo, nombre, descripcion, precio) KEY(id) VALUES
(4, 'PROD-004', 'Monitor 24"', 'Monitor LED Full HD 24 pulgadas', 159.99);

MERGE INTO producto (id, codigo, nombre, descripcion, precio) KEY(id) VALUES
(5, 'PROD-005', 'Disco Duro Externo', 'Disco duro externo 2TB USB 3.0', 79.99);

-- Insertar inventario inicial
MERGE INTO inventario (id, producto_id, cantidad_disponible, cantidad_minima, ubicacion) KEY(id) VALUES
(1, 1, 15, 5, 'Almacén A, Estante 1');

MERGE INTO inventario (id, producto_id, cantidad_disponible, cantidad_minima, ubicacion) KEY(id) VALUES
(2, 2, 30, 10, 'Almacén A, Estante 2');

MERGE INTO inventario (id, producto_id, cantidad_disponible, cantidad_minima, ubicacion) KEY(id) VALUES
(3, 3, 45, 15, 'Almacén A, Estante 2');

MERGE INTO inventario (id, producto_id, cantidad_disponible, cantidad_minima, ubicacion) KEY(id) VALUES
(4, 4, 20, 5, 'Almacén B, Estante 1');

MERGE INTO inventario (id, producto_id, cantidad_disponible, cantidad_minima, ubicacion) KEY(id) VALUES
(5, 5, 25, 8, 'Almacén B, Estante 2');
