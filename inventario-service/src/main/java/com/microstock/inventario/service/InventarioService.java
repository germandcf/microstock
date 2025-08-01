package com.microstock.inventario.service;

import com.microstock.inventario.client.ProductosClient;
import com.microstock.inventario.dto.CompraResponse;
import com.microstock.inventario.dto.ProductoResponse;
import com.microstock.inventario.dto.RealizarCompraRequest;
import com.microstock.inventario.entity.Compra;
import com.microstock.inventario.entity.Inventario;
import com.microstock.inventario.exception.InsufficientStockException;
import com.microstock.inventario.exception.InvalidRequestException;
import com.microstock.inventario.exception.ProductNotFoundException;
import com.microstock.inventario.repository.CompraRepository;
import com.microstock.inventario.repository.InventarioRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventarioService {

    private final ProductosClient productosClient;
    private final InventarioRepository inventarioRepository;
    private final CompraRepository compraRepository;
    private final InventarioEventService inventarioEventService;

    @Value("${app.api-key:inventario-secret-key}")
    private String apiKey;

    public Mono<Map<String, Object>> consultarInventario(Long productId) {
        return Mono.fromCallable(() -> inventarioRepository.findByProductoId(productId))
            .map(inventarioOpt -> {
                if (inventarioOpt.isPresent()) {
                    Inventario inv = inventarioOpt.get();
                    Map<String, Object> resp = new java.util.HashMap<>();
                    resp.put("producto_id", inv.getProductoId());
                    resp.put("cantidad", inv.getCantidad());
                    return resp;
                } else {
                    throw new RuntimeException("No existe inventario para el producto con ID: " + productId);
                }
            });
    }

    @Transactional
    public Mono<Map<String, Object>> actualizarInventario(Long productId, Map<String, Object> request) {
        log.info("Actualizando inventario - Producto: {}, Solicitud: {}", productId, request);

        try {
            // Extraer los datos de la solicitud
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) request.get("data");

            if (data == null || !data.containsKey("attributes")) {
                throw new InvalidRequestException("Formato de solicitud inválido. Se esperaba el campo 'data.attributes'");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> attributes = (Map<String, Object>) data.get("attributes");

            if (!attributes.containsKey("quantity")) {
                throw new InvalidRequestException("El campo 'quantity' es requerido");
            }

            int nuevaCantidad = ((Number) attributes.get("quantity")).intValue();

            if (productId <= 0) {
                throw new InvalidRequestException("El ID del producto debe ser un número positivo");
            }

            if (nuevaCantidad < 0) {
                throw new InvalidRequestException("La cantidad no puede ser negativa");
            }

            try {
                // Verificar que el producto existe en el microservicio de productos
                return Mono.fromCallable(() -> {
                    try {
                        ResponseEntity<ProductoResponse> productoResponse = productosClient.obtenerProducto(productId, apiKey);
                        if (!productoResponse.getStatusCode().is2xxSuccessful() || productoResponse.getBody() == null) {
                            throw new ProductNotFoundException("Producto no encontrado con ID: " + productId);
                        }

                        Optional<Inventario> inventarioOpt = inventarioRepository.findByProductoId(productId);
                        Inventario inventario = inventarioOpt.orElse(new Inventario());
                        inventario.setProductoId(productId);
                        int cantidadAnterior = inventario.getCantidad();

                        inventario.setCantidad(nuevaCantidad);
                        inventarioRepository.save(inventario);

                        // Emitir evento de inventario actualizado
                        inventarioEventService.emitirInventarioActualizado(inventario, cantidadAnterior);

                        log.info("Inventario actualizado exitosamente - Producto: {}, Anterior: {}, Nuevo: {}",
                                productId, cantidadAnterior, nuevaCantidad);

                        // Crear respuesta con información del producto
                        return crearRespuestaActualizacion(productoResponse.getBody(), cantidadAnterior, nuevaCantidad);
                    } catch (FeignException e) {
                        if (e.status() == 404) {
                            throw new ProductNotFoundException("Producto no encontrado con ID: " + productId);
                        }
                        throw new RuntimeException("Error al comunicarse con el servicio de productos: " + e.getMessage());
                    }
                });
            } catch (Exception e) {
                log.error("Error al actualizar inventario", e);
                return Mono.error(e);
            }
        } catch (ClassCastException e) {
            log.error("Error de tipo en los datos de la solicitud", e);
            return Mono.error(new InvalidRequestException("Formato de datos inválido en la solicitud"));
        } catch (NullPointerException e) {
            log.error("Datos faltantes en la solicitud", e);
            return Mono.error(new InvalidRequestException("Datos incompletos en la solicitud"));
        }
    }

    @Transactional
    public Mono<CompraResponse> realizarCompra(RealizarCompraRequest request) {
        log.info("Procesando compra: {}", request);

        Long productId = request.getData().getAttributes().getProductId();
        Integer cantidad = request.getData().getAttributes().getQuantity();

        if (productId == null || productId <= 0) {
            return Mono.error(new InvalidRequestException("ID de producto inválido"));
        }

        if (cantidad == null || cantidad <= 0) {
            return Mono.error(new InvalidRequestException("La cantidad debe ser mayor a cero"));
        }

        try {
            // Verificar que el producto existe en el microservicio de productos
            return Mono.fromCallable(() -> {
                try {
                    // Obtener información del producto desde el microservicio de productos
                    ResponseEntity<ProductoResponse> productoResponse = productosClient.obtenerProducto(productId, apiKey);
                    if (!productoResponse.getStatusCode().is2xxSuccessful() || productoResponse.getBody() == null) {
                        throw new ProductNotFoundException("Producto no encontrado con ID: " + productId);
                    }

                    // Obtener el precio del producto desde la respuesta
                    BigDecimal precioUnitario = productoResponse.getBody().getData().getAttributes().getPrice();

                    Optional<Inventario> inventarioOpt = inventarioRepository.findByProductoId(productId);

                    if (!inventarioOpt.isPresent()) {
                        throw new ProductNotFoundException("No existe inventario para el producto con ID: " + productId);
                    }

                    Inventario inventario = inventarioOpt.get();

                    if (inventario.getCantidad() < cantidad) {
                        throw new InsufficientStockException(
                            "Stock insuficiente",
                            inventario.getProductoId(),
                            productoResponse.getBody().getData().getAttributes().getName(),
                            inventario.getCantidad(),
                            cantidad
                        );
                    }

                    // Actualizar inventario
                    int cantidadAnterior = inventario.getCantidad();
                    inventario.setCantidad(cantidadAnterior - cantidad);
                    inventarioRepository.save(inventario);

                    // Registrar compra
                    BigDecimal precioTotal = precioUnitario.multiply(new BigDecimal(cantidad));

                    Compra compra = new Compra();
                    compra.setProductoId(productId);
                    compra.setCantidad(cantidad);
                    compra.setPrecioTotal(precioTotal);
                    compra.setFechaCompra(LocalDateTime.now());

                    Compra compraGuardada = compraRepository.save(compra);

                    // Emitir evento de compra realizada
                    inventarioEventService.emitirCompraRealizada(productId, cantidad, precioTotal);

                    log.info("Compra realizada exitosamente - Producto: {}, Cantidad: {}, Total: {}",
                            productId, cantidad, precioTotal);

                    // Crear respuesta con información del producto
                    return CompraResponse.builder()
                            .data(CompraResponse.CompraData.builder()
                                    .type("compra")
                                    .id(compraGuardada.getId().toString())
                                    .attributes(CompraResponse.CompraAttributes.builder()
                                            .productoId(productId)
                                            .nombreProducto(productoResponse.getBody().getData().getAttributes().getName())
                                            .cantidad(cantidad)
                                            .precioUnitario(precioUnitario)
                                            .precioTotal(precioTotal)
                                            .fechaCompra(compraGuardada.getFechaCompra())
                                            .build())
                                    .build())
                            .build();
                } catch (FeignException e) {
                    if (e.status() == 404) {
                        throw new ProductNotFoundException("Producto no encontrado con ID: " + productId);
                    }
                    throw new RuntimeException("Error al comunicarse con el servicio de productos: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error al procesar la compra", e);
            return Mono.error(e);
        }
    }

    private Map<String, Object> crearRespuestaInventario(ProductoResponse producto, int cantidad) {
        Map<String, Object> response = new HashMap<>();

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("type", "inventario");
        dataMap.put("id", producto.getData().getId());

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto", producto.getData().getAttributes().getName());
        attributes.put("cantidad", cantidad);
        attributes.put("precioUnitario", producto.getData().getAttributes().getPrice());

        dataMap.put("attributes", attributes);
        response.put("data", dataMap);

        return response;
    }

    private Map<String, Object> crearRespuestaActualizacion(ProductoResponse producto, int cantidadAnterior, int nuevaCantidad) {
        Map<String, Object> response = new HashMap<>();

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("type", "inventario-actualizado");
        dataMap.put("id", producto.getData().getId());

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto", producto.getData().getAttributes().getName());
        attributes.put("cantidadAnterior", cantidadAnterior);
        attributes.put("cantidadNueva", nuevaCantidad);
        attributes.put("precioUnitario", producto.getData().getAttributes().getPrice());

        dataMap.put("attributes", attributes);
        response.put("data", dataMap);

        return response;
    }
}