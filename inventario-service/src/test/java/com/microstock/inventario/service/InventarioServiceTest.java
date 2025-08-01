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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private ProductosClient productosClient;
    
    @Mock
    private InventarioRepository inventarioRepository;
    
    @Mock
    private CompraRepository compraRepository;
    
    @Mock
    private InventarioEventService inventarioEventService;
    
    @InjectMocks
    private InventarioService inventarioService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(inventarioService, "apiKey", "test-api-key");
    }

    @Test
    void consultarInventario_ProductoExiste_RetornaInventario() {
        Long productId = 1L;
        Inventario inventario = new Inventario();
        inventario.setProductoId(productId);
        inventario.setCantidad(10);
        
        when(inventarioRepository.findByProductoId(productId))
            .thenReturn(Optional.of(inventario));

        StepVerifier.create(inventarioService.consultarInventario(productId))
            .expectNextMatches(result -> {
                Map<String, Object> map = (Map<String, Object>) result;
                return map.get("producto_id").equals(productId) && 
                       map.get("cantidad").equals(10);
            })
            .verifyComplete();
    }

    @Test
    void consultarInventario_ProductoNoExiste_LanzaExcepcion() {
        Long productId = 1L;
        when(inventarioRepository.findByProductoId(productId))
            .thenReturn(Optional.empty());

        StepVerifier.create(inventarioService.consultarInventario(productId))
            .expectError(RuntimeException.class)
            .verify();
    }

    @Test
    void actualizarInventario_RequestValido_ActualizaExitosamente() {
        Long productId = 1L;
        Map<String, Object> request = createValidUpdateRequest(5);
        
        ProductoResponse productoResponse = createProductoResponse(productId, "Test Product", BigDecimal.valueOf(100));
        ResponseEntity<ProductoResponse> responseEntity = ResponseEntity.ok(productoResponse);
        
        Inventario inventario = new Inventario();
        inventario.setProductoId(productId);
        inventario.setCantidad(3);
        
        when(productosClient.obtenerProducto(productId, "test-api-key"))
            .thenReturn(responseEntity);
        when(inventarioRepository.findByProductoId(productId))
            .thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any(Inventario.class)))
            .thenReturn(inventario);

        StepVerifier.create(inventarioService.actualizarInventario(productId, request))
            .expectNextMatches(result -> {
                Map<String, Object> map = (Map<String, Object>) result;
                Map<String, Object> data = (Map<String, Object>) map.get("data");
                return data.get("type").equals("inventario-actualizado");
            })
            .verifyComplete();

        verify(inventarioEventService).emitirInventarioActualizado(any(Inventario.class), eq(3));
    }

    @Test
    void actualizarInventario_RequestInvalido_LanzaExcepcion() {
        Long productId = 1L;
        Map<String, Object> request = new HashMap<>();

        try {
            inventarioService.actualizarInventario(productId, request).block();
            fail("Se esperaba InvalidRequestException");
        } catch (InvalidRequestException e) {
            // Test pasa si se lanza la excepción esperada
            assertTrue(true);
        }
    }

    @Test
    void realizarCompra_CompraValida_ProcesaExitosamente() {
        Long productId = 1L;
        Integer cantidad = 2;
        RealizarCompraRequest request = createValidCompraRequest(productId, cantidad);
        
        ProductoResponse productoResponse = createProductoResponse(productId, "Test Product", BigDecimal.valueOf(100));
        ResponseEntity<ProductoResponse> responseEntity = ResponseEntity.ok(productoResponse);
        
        Inventario inventario = new Inventario();
        inventario.setProductoId(productId);
        inventario.setCantidad(5);
        
        Compra compra = new Compra();
        compra.setId(1L);
        compra.setProductoId(productId);
        compra.setCantidad(cantidad);
        compra.setPrecioTotal(BigDecimal.valueOf(200));
        compra.setFechaCompra(LocalDateTime.now());
        
        when(productosClient.obtenerProducto(productId, "test-api-key"))
            .thenReturn(responseEntity);
        when(inventarioRepository.findByProductoId(productId))
            .thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any(Inventario.class)))
            .thenReturn(inventario);
        when(compraRepository.save(any(Compra.class)))
            .thenReturn(compra);

        StepVerifier.create(inventarioService.realizarCompra(request))
            .expectNextMatches(result -> {
                return result.getData().getAttributes().getProductoId().equals(productId) &&
                       result.getData().getAttributes().getCantidad().equals(cantidad);
            })
            .verifyComplete();

        verify(inventarioEventService).emitirCompraRealizada(eq(productId), eq(cantidad), any(BigDecimal.class));
    }

    @Test
    void realizarCompra_StockInsuficiente_LanzaExcepcion() {
        Long productId = 1L;
        Integer cantidad = 10;
        RealizarCompraRequest request = createValidCompraRequest(productId, cantidad);
        
        ProductoResponse productoResponse = createProductoResponse(productId, "Test Product", BigDecimal.valueOf(100));
        ResponseEntity<ProductoResponse> responseEntity = ResponseEntity.ok(productoResponse);
        
        Inventario inventario = new Inventario();
        inventario.setProductoId(productId);
        inventario.setCantidad(5);
        
        when(productosClient.obtenerProducto(productId, "test-api-key"))
            .thenReturn(responseEntity);
        when(inventarioRepository.findByProductoId(productId))
            .thenReturn(Optional.of(inventario));

        StepVerifier.create(inventarioService.realizarCompra(request))
            .expectError(InsufficientStockException.class)
            .verify();
    }

    private Map<String, Object> createValidUpdateRequest(int quantity) {
        Map<String, Object> request = new HashMap<>();
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> attributes = new HashMap<>();
        
        attributes.put("quantity", quantity);
        data.put("attributes", attributes);
        request.put("data", data);
        
        return request;
    }

    private ProductoResponse createProductoResponse(Long id, String name, BigDecimal price) {
        ProductoResponse.ProductoData data = ProductoResponse.ProductoData.builder()
            .id(id.toString())
            .type("producto")
            .attributes(ProductoResponse.ProductoAttributes.builder()
                .nombre(name)
                .precio(price)
                .build())
            .build();
            
        return ProductoResponse.builder()
            .data(data)
            .build();
    }

    private RealizarCompraRequest createValidCompraRequest(Long productId, Integer cantidad) {
        RealizarCompraRequest.RequestData data = RealizarCompraRequest.RequestData.builder()
            .attributes(RealizarCompraRequest.Attributes.builder()
                .productId(productId)
                .quantity(cantidad)
                .clienteId("CLI-123")
                .build())
            .build();
            
        return RealizarCompraRequest.builder()
            .data(data)
            .build();
    }
}