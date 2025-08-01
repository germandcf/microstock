package com.microstock.inventario.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

/**
 * Excepción lanzada cuando no se encuentra un producto en el sistema.
 * Devuelve un código de estado HTTP 404 (Not Found) cuando se produce.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ProductoNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Construye una nueva excepción con un mensaje de error.
     *
     * @param message el mensaje de error detallado
     */
    public ProductoNotFoundException(String message) {
        super(message);
    }

    /**
     * Construye una nueva excepción con un mensaje de error y una causa.
     *
     * @param message el mensaje de error detallado
     * @param cause   la causa de la excepción
     */
    public ProductoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Construye una nueva excepción para cuando no se encuentra un producto por su ID.
     *
     * @param id el ID del producto que no se encontró
     * @return una nueva instancia de ProductoNotFoundException
     */
    public static ProductoNotFoundException fromId(Long id) {
        return new ProductoNotFoundException(String.format("No se encontró ningún producto con el ID: %d", id));
    }

    /**
     * Construye una nueva excepción para cuando no se encuentra un producto por su SKU.
     *
     * @param sku el SKU del producto que no se encontró
     * @return una nueva instancia de ProductoNotFoundException
     */
    public static ProductoNotFoundException fromSku(String sku) {
        return new ProductoNotFoundException(String.format("No se encontró ningún producto con el SKU: %s", sku));
    }
}
