-- Crear base de datos para productos
CREATE DATABASE IF NOT EXISTS productos_db;
USE productos_db;

-- Drop tables if they exist (clean start)
DROP TABLE IF EXISTS inventario;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS compras;


-- Crear tablas para productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    descripcion TEXT
);

-- Crear base de datos para inventario
CREATE DATABASE IF NOT EXISTS inventario_db;
USE inventario_db;

-- Crear tablas para inventario
CREATE TABLE IF NOT EXISTS inventario (
    producto_id BIGINT PRIMARY KEY,
    cantidad INT NOT NULL,
    FOREIGN KEY (producto_id) REFERENCES productos_db.productos (id)
);

CREATE TABLE IF NOT EXISTS compras (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    fecha_compra TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    precio_total DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (producto_id) REFERENCES productos_db.productos (id)
);