-- Insertar productos de ejemplo si no existen
INSERT IGNORE INTO productos (id, nombre, precio, descripcion) VALUES 
(1, 'Laptop Dell XPS 13', 1299.99, 'Laptop ultrabook con procesador Intel i7'),
(2, 'Mouse Logitech MX Master', 99.99, 'Mouse inalámbrico ergonómico'),
(3, 'Teclado Mecánico Corsair', 149.99, 'Teclado mecánico RGB para gaming'),
(4, 'Monitor Samsung 27"', 299.99, 'Monitor 4K UHD de 27 pulgadas'),
(5, 'Auriculares Sony WH-1000XM4', 349.99, 'Auriculares con cancelación de ruido');