package com.microstock.inventario.client;

import com.microstock.inventario.dto.ProductoResponse;
import java.math.BigDecimal;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Clase de respaldo (fallback) para el cliente de productos.
 * Se activa cuando el servicio de productos no está disponible o falla.
 */
@Slf4j
@Component
public class ProductosClientFallback implements FallbackFactory<ProductosClient> {

    @Override
    public ProductosClient create(Throwable cause) {
        return new ProductosClient() {
            @Override
            public ResponseEntity<ProductoResponse> obtenerProducto(Long id, String apiKey) {
                log.error("Fallback: No se pudo obtener el producto con ID: {}. Razón: {}", 
                         id, cause.getMessage());
                
                if (cause instanceof FeignException.NotFound) {
                    return ResponseEntity.notFound().build();
                }
                
                // Retornar una respuesta de error genérica
                ProductoResponse errorResponse = ProductoResponse.builder()
                    .data(ProductoResponse.ProductoData.builder()
                        .type("productos")
                        .id(String.valueOf(id))
                        .attributes(ProductoResponse.ProductoAttributes.builder()
                            .nombre("Producto no disponible")
                            .descripcion("El servicio de productos no está disponible temporalmente")
                            .precio(BigDecimal.ZERO)
                            .sku("N/A")
                            .stockDisponible(0)
                            .activo(false)
                            .build())
                        .build())
                    .build();
                    
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
            }

            @Override
            public Boolean validarProducto(Long id, String apiKey) {
                log.warn("Fallback: Validación de producto con ID: {} no disponible. Razón: {}", 
                        id, cause.getMessage());
                // En caso de fallo, asumimos que el producto no existe para evitar falsos positivos
                return false;
            }

            @Override
            public Boolean validarMultiplesProductos(String ids, String apiKey) {
                log.warn("Fallback: Validación de múltiples productos no disponible. Razón: {}", 
                        cause.getMessage());
                // En caso de fallo, asumimos que los productos no existen para evitar falsos positivos
                return false;
            }
        };
    }
}
