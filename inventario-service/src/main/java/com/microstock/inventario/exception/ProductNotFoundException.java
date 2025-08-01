package com.microstock.inventario.exception;

/**
 * Excepción lanzada cuando no se encuentra un producto en el sistema
 */
public class ProductNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public ProductNotFoundException(String message) {
        super(message);
    }
    
    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static ProductNotFoundException forProductId(Long productId) {
        return new ProductNotFoundException(String.format("No se encontró el producto con ID: %d", productId));
    }
}