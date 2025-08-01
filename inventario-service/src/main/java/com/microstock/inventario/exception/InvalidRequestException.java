package com.microstock.inventario.exception;

/**
 * Excepción lanzada cuando una solicitud no cumple con las validaciones requeridas
 */
public class InvalidRequestException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    public InvalidRequestException(String message) {
        super(message);
    }
    
    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}