package com.microstock.inventario.client;

import com.microstock.inventario.dto.ProductoResponse;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductosClientTest {

    @Mock
    private ProductosClient productosClient;

    @Test
    void obtenerProducto_ProductoExiste_RetornaProducto() {
        Long productId = 1L;
        String apiKey = "test-api-key";
        
        ProductoResponse productoResponse = ProductoResponse.builder()
            .data(ProductoResponse.ProductoData.builder()
                .id("1")
                .type("producto")
                .attributes(ProductoResponse.ProductoAttributes.builder()
                    .nombre("Test Product")
                    .precio(BigDecimal.valueOf(100))
                    .build())
                .build())
            .build();
            
        ResponseEntity<ProductoResponse> responseEntity = ResponseEntity.ok(productoResponse);

        when(productosClient.obtenerProducto(productId, apiKey)).thenReturn(responseEntity);

        ResponseEntity<ProductoResponse> result = productosClient.obtenerProducto(productId, apiKey);

        assertNotNull(result);
        assertTrue(result.getStatusCode().is2xxSuccessful());
        assertNotNull(result.getBody());
        assertEquals("Test Product", result.getBody().getData().getAttributes().getName());
        assertEquals(BigDecimal.valueOf(100), result.getBody().getData().getAttributes().getPrice());
        
        verify(productosClient).obtenerProducto(productId, apiKey);
    }

    @Test
    void obtenerProducto_ProductoNoExiste_LanzaFeignException() {
        Long productId = 999L;
        String apiKey = "test-api-key";

        when(productosClient.obtenerProducto(productId, apiKey))
            .thenThrow(FeignException.NotFound.class);

        assertThrows(FeignException.NotFound.class, () -> {
            productosClient.obtenerProducto(productId, apiKey);
        });

        verify(productosClient).obtenerProducto(productId, apiKey);
    }
}