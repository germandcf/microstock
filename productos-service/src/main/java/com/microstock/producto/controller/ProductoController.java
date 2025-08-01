package com.microstock.producto.controller;

import com.microstock.producto.dto.ProductoRequest;
import com.microstock.producto.dto.ProductoResponse;
import com.microstock.producto.exception.ResourceNotFoundException;
import com.microstock.producto.service.IProductoService;
import com.microstock.producto.service.IMicroserviceClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "API para gestión de productos")
public class ProductoController {

    private final IProductoService productoService;
    private final IMicroserviceClient microserviceClient;
    private static final Logger logger = LoggerFactory.getLogger(ProductoController.class);

    @GetMapping
    @Operation(summary = "Listar todos los productos", description = "Obtiene la lista de todos los productos")
    public ResponseEntity<List<ProductoResponse>> listarProductos() {
        return ResponseEntity.ok(productoService.obtenerTodosLosProductos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Obtiene un producto específico por su ID")
    public ResponseEntity<ProductoResponse> obtenerProducto(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerProductoPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Crea un nuevo producto")
    public ResponseEntity<ProductoResponse> crearProducto(@Valid @RequestBody ProductoRequest request) {
        return new ResponseEntity<>(
                productoService.crearProducto(request),
                HttpStatus.CREATED
        );
    }

    // Nuevo endpoint para demostrar la comunicación con el microservicio de inventario
    @GetMapping("/comunicacion-externa")
    @Operation(summary = "Ejemplo de comunicación con microservicio de inventario", description = "Obtiene datos de inventario del microservicio de inventario")
    public Mono<ResponseEntity<String>> comunicacionExterna() {
        logger.info("Iniciando comunicación con microservicio de inventario");
        return microserviceClient.obtenerDatos()
                .map(datos -> {
                    logger.info("Datos recibidos del microservicio de inventario: {}", datos);
                    return ResponseEntity.ok(datos);
                })
                .onErrorResume(WebClientResponseException.class, ex -> {
                    logger.error("Error de WebClient: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
                    return Mono.just(ResponseEntity.status(ex.getStatusCode())
                            .body(ex.getResponseBodyAsString()));
                })
                .onErrorResume(error -> {
                    logger.error("Error en la comunicación con el microservicio de inventario: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                            .body("Error al comunicarse con el microservicio de inventario: " + error.getMessage()));
                })
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Endpoint para simular una compra
    @PostMapping("/comprar")
    @Operation(summary = "Realizar compra", description = "Simula una compra de un producto")
    public Mono<ResponseEntity<String>> comprar(@RequestParam Long productId, @RequestParam Integer cantidad) {
        logger.info("Iniciando proceso de compra para el producto {} con cantidad {}", productId, cantidad);
        return microserviceClient.realizarCompra(productId, cantidad)
                .map(resultado -> {
                    logger.info("Compra realizada exitosamente: {}", resultado);
                    return ResponseEntity.ok(resultado);
                })
                .onErrorResume(WebClientResponseException.class, ex -> {
                    logger.error("Error de WebClient al realizar la compra: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
                    return Mono.just(ResponseEntity.status(ex.getStatusCode())
                            .body(ex.getResponseBodyAsString()));
                })
                .onErrorResume(error -> {
                    logger.error("Error al realizar la compra: {}", error.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Error al realizar la compra: " + error.getMessage()));
                });
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        logger.error("Error no controlado: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno del servidor: " + ex.getMessage());
    }
}
