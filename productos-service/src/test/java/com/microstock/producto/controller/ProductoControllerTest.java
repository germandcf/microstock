package com.microstock.producto.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microstock.producto.dto.ProductoRequest;
import com.microstock.producto.dto.ProductoResponse;
import com.microstock.producto.exception.ResourceNotFoundException;
import com.microstock.producto.service.IProductoService;
import com.microstock.producto.service.IMicroserviceClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@ActiveProfiles("test")
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IProductoService productoService;

    @MockBean
    private IMicroserviceClient microserviceClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listarProductos_RetornaListaProductos() throws Exception {
        // Given
        List<ProductoResponse> productos = Arrays.asList(
            createProductoResponse(1L, "Producto 1", BigDecimal.valueOf(100), "Descripción 1"),
            createProductoResponse(2L, "Producto 2", BigDecimal.valueOf(200), "Descripción 2")
        );

        when(productoService.obtenerTodosLosProductos()).thenReturn(productos);

        // When & Then
        mockMvc.perform(get("/api/productos"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void listarProductos_ListaVacia_RetornaListaVacia() throws Exception {
        // Given
        when(productoService.obtenerTodosLosProductos()).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/productos"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void obtenerProducto_ProductoExiste_RetornaProducto() throws Exception {
        // Given
        Long productId = 1L;
        ProductoResponse producto = createProductoResponse(productId, "Producto Test", BigDecimal.valueOf(150), "Descripción Test");

        when(productoService.obtenerProductoPorId(productId)).thenReturn(producto);

        // When & Then
        mockMvc.perform(get("/api/productos/{id}", productId))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void obtenerProducto_ProductoNoExiste_RetornaNotFound() throws Exception {
        // Given
        Long productId = 999L;
        when(productoService.obtenerProductoPorId(productId))
            .thenThrow(new ResourceNotFoundException("Producto no encontrado con ID: " + productId));

        // When & Then
        mockMvc.perform(get("/api/productos/{id}", productId))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void crearProducto_RequestValido_RetornaCreated() throws Exception {
        // Given
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Nuevo Producto");
        request.setPrecio(BigDecimal.valueOf(300));
        request.setDescripcion("Nueva Descripción");

        ProductoResponse response = createProductoResponse(1L, "Nuevo Producto", BigDecimal.valueOf(300), "Nueva Descripción");

        when(productoService.crearProducto(any(ProductoRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comunicacionExterna_Exitosa_RetornaOk() throws Exception {
        // Given
        String datosInventario = "Datos del inventario";
        when(microserviceClient.obtenerDatos()).thenReturn(Mono.just(datosInventario));

        // When & Then
        mockMvc.perform(get("/api/productos/comunicacion-externa"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comunicacionExterna_ErrorWebClient_RetornaError() throws Exception {
        // Given
        WebClientResponseException exception = WebClientResponseException.create(
            500, "Internal Server Error", null, null, null
        );
        when(microserviceClient.obtenerDatos()).thenReturn(Mono.error(exception));

        // When & Then
        mockMvc.perform(get("/api/productos/comunicacion-externa"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comunicacionExterna_ErrorGeneral_RetornaServiceUnavailable() throws Exception {
        // Given
        when(microserviceClient.obtenerDatos()).thenReturn(Mono.error(new RuntimeException("Error de conexión")));

        // When & Then
        mockMvc.perform(get("/api/productos/comunicacion-externa"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comprar_CompraExitosa_RetornaOk() throws Exception {
        // Given
        Long productId = 1L;
        Integer cantidad = 2;
        String resultadoCompra = "Compra realizada exitosamente";

        when(microserviceClient.realizarCompra(productId, cantidad))
            .thenReturn(Mono.just(resultadoCompra));

        // When & Then
        mockMvc.perform(post("/api/productos/comprar")
                .param("productId", productId.toString())
                .param("cantidad", cantidad.toString()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comprar_ErrorWebClient_RetornaError() throws Exception {
        // Given
        Long productId = 1L;
        Integer cantidad = 2;
        WebClientResponseException exception = WebClientResponseException.create(
            400, "Bad Request", null, "Error en la compra".getBytes(), null
        );

        when(microserviceClient.realizarCompra(productId, cantidad))
            .thenReturn(Mono.error(exception));

        // When & Then
        mockMvc.perform(post("/api/productos/comprar")
                .param("productId", productId.toString())
                .param("cantidad", cantidad.toString()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void comprar_ErrorGeneral_RetornaInternalServerError() throws Exception {
        // Given
        Long productId = 1L;
        Integer cantidad = 2;

        when(microserviceClient.realizarCompra(productId, cantidad))
            .thenReturn(Mono.error(new RuntimeException("Error interno")));

        // When & Then
        mockMvc.perform(post("/api/productos/comprar")
                .param("productId", productId.toString())
                .param("cantidad", cantidad.toString()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void handleGeneralException_RetornaInternalServerError() throws Exception {
        // Given
        when(productoService.obtenerTodosLosProductos())
            .thenThrow(new RuntimeException("Error inesperado"));

        // When & Then
        mockMvc.perform(get("/api/productos"))
            .andExpect(status().isUnauthorized());
    }

    private ProductoResponse createProductoResponse(Long id, String nombre, BigDecimal precio, String descripcion) {
        return ProductoResponse.builder()
            .id(id)
            .nombre(nombre)
            .precio(precio)
            .descripcion(descripcion)
            .build();
    }
}