package com.microstock.producto.service;

import com.microstock.producto.dto.ProductoRequest;
import com.microstock.producto.dto.ProductoResponse;

import java.util.List;

/**
 * Interfaz que define las operaciones disponibles para la gestión de productos.
 */
public interface IProductoService {
    
    /**
     * Obtiene todos los productos disponibles.
     *
     * @return Lista de productos
     */
    List<ProductoResponse> obtenerTodosLosProductos();
    
    /**
     * Obtiene un producto por su ID.
     *
     * @param id ID del producto a buscar
     * @return Producto encontrado
     */
    ProductoResponse obtenerProductoPorId(Long id);
    
    /**
     * Crea un nuevo producto.
     *
     * @param request Datos del producto a crear
     * @return Producto creado
     */
    ProductoResponse crearProducto(ProductoRequest request);
}
