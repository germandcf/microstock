package com.microstock.inventario.client;

import com.microstock.inventario.dto.ProductoResponse;
import com.microstock.inventario.exception.ProductoNotFoundException;
import feign.FeignException;
import feign.RequestInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Cliente Feign para interactuar con el servicio de productos.
 * Incluye manejo de errores, reintentos y circuit breaker.
 */
@FeignClient(
    name = "productos-service",
    url = "${app.productos-service.url:http://localhost:8081}",
    configuration = ProductosClient.ClientConfig.class,
    fallbackFactory = ProductosClientFallback.class
)
public interface ProductosClient {
    
    Logger log = LoggerFactory.getLogger(ProductosClient.class);

    /**
     * Obtiene un producto por su ID.
     *
     * @param id      el ID del producto
     * @param apiKey  la clave API para autenticación
     * @return el producto encontrado
     */
    @Operation(summary = "Obtener un producto por ID", description = "Obtiene los detalles de un producto específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping(value = "/api/productos/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @CircuitBreaker(name = "productos-service", fallbackMethod = "obtenerProductoFallback")
    @Retry(name = "productos-service")
    ResponseEntity<ProductoResponse> obtenerProducto(
        @Parameter(description = "ID del producto a buscar", required = true, example = "1")
        @PathVariable("id") Long id,
        
        @Parameter(description = "Clave API para autenticación", required = true, example = "api-key-secreta")
        @RequestHeader("X-API-KEY") String apiKey
    );

    /**
     * Valida si un producto existe.
     *
     * @param id      el ID del producto a validar
     * @param apiKey  la clave API para autenticación
     * @return true si el producto existe, false en caso contrario
     */
    @Operation(summary = "Validar existencia de producto", description = "Verifica si un producto con el ID dado existe")
    @GetMapping(value = "/api/productos/validate", produces = MediaType.APPLICATION_JSON_VALUE)
    @CircuitBreaker(name = "productos-service", fallbackMethod = "validarProductoFallback")
    @Retry(name = "productos-service")
    Boolean validarProducto(
        @Parameter(description = "ID del producto a validar", required = true, example = "1")
        @RequestParam("id") Long id,
        
        @Parameter(description = "Clave API para autenticación", required = true, example = "api-key-secreta")
        @RequestHeader("X-API-KEY") String apiKey
    );

    /**
     * Valida si todos los productos en la lista de IDs existen.
     *
     * @param ids     cadena de IDs separados por comas
     * @param apiKey  la clave API para autenticación
     * @return true si todos los productos existen, false en caso contrario
     */
    @Operation(summary = "Validar múltiples productos", description = "Verifica si todos los productos en la lista de IDs existen")
    @GetMapping(value = "/api/productos/validate-multiple", produces = MediaType.APPLICATION_JSON_VALUE)
    @CircuitBreaker(name = "productos-service", fallbackMethod = "validarMultiplesProductosFallback")
    @Retry(name = "productos-service")
    Boolean validarMultiplesProductos(
        @Parameter(description = "IDs de productos separados por comas", required = true, example = "1,2,3")
        @RequestParam("ids") String ids,
        
        @Parameter(description = "Clave API para autenticación", required = true, example = "api-key-secreta")
        @RequestHeader("X-API-KEY") String apiKey
    );

    /**
     * Configuración del cliente Feign.
     */
    class ClientConfig {
        @Value("${app.productos-service.api-key:productos-secret-key}")
        private String productosApiKey;

        /**
         * Interceptor para agregar la clave API a las solicitudes.
         */
        @Bean
        public RequestInterceptor requestInterceptor() {
            return requestTemplate -> {
                requestTemplate.header("X-API-KEY", productosApiKey);
                requestTemplate.header("Content-Type", MediaType.APPLICATION_JSON_VALUE);
                requestTemplate.header("Accept", MediaType.APPLICATION_JSON_VALUE);
            };
        }

        @Bean
        public ErrorDecoder errorDecoder() {
            return (methodKey, response) -> {
                if (response.status() == 404) {
                    return new ProductoNotFoundException("Producto no encontrado");
                }
                return new RuntimeException("Error al llamar al servicio de productos: " + response.reason());
            };
        }

        @Bean
        public Retryer retryer() {
            return new Retryer.Default(
                100, // initialIntervalMs
                1000, // maxIntervalMs
                3     // maxAttempts
            );
        }
    }
}