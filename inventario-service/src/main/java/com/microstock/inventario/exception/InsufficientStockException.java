package com.microstock.inventario.exception;

import lombok.Getter;

/**
 * Excepción lanzada cuando no hay suficiente stock para realizar una operación
 */
@Getter
public class InsufficientStockException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    private final Long productId;
    private final String productName;
    private final int availableStock;
    private final int requestedQuantity;
    
    public InsufficientStockException(String message, Long productId, String productName, int availableStock, int requestedQuantity) {
        super(String.format("%s (Producto: %s, Disponible: %d, Solicitado: %d)", 
            message, productName, availableStock, requestedQuantity));
        this.productId = productId;
        this.productName = productName;
        this.availableStock = availableStock;
        this.requestedQuantity = requestedQuantity;
    }
    
    public InsufficientStockException(String message, Long productId, String productName, int availableStock, int requestedQuantity, Throwable cause) {
        super(String.format("%s (Producto: %s, Disponible: %d, Solicitado: %d)", 
            message, productName, availableStock, requestedQuantity), cause);
        this.productId = productId;
        this.productName = productName;
        this.availableStock = availableStock;
        this.requestedQuantity = requestedQuantity;
    }
}