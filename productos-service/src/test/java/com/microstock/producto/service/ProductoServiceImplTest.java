package com.microstock.producto.service;

import com.microstock.producto.dto.ProductoRequest;
import com.microstock.producto.dto.ProductoResponse;
import com.microstock.producto.exception.ResourceNotFoundException;
import com.microstock.producto.model.Producto;
import com.microstock.producto.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void obtenerTodosLosProductos_RetornaListaProductos() {
        // Given
        List<Producto> productos = Arrays.asList(
            createProducto(1L, "Producto 1", BigDecimal.valueOf(100), "Descripción 1"),
            createProducto(2L, "Producto 2", BigDecimal.valueOf(200), "Descripción 2")
        );

        when(productoRepository.findAll()).thenReturn(productos);

        // When
        List<ProductoResponse> result = productoService.obtenerTodosLosProductos();

        // Then
        assertEquals(2, result.size());
        assertEquals("Producto 1", result.get(0).getNombre());
        assertEquals("Producto 2", result.get(1).getNombre());
        verify(productoRepository).findAll();
    }

    @Test
    void obtenerTodosLosProductos_ListaVacia_RetornaListaVacia() {
        // Given
        when(productoRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<ProductoResponse> result = productoService.obtenerTodosLosProductos();

        // Then
        assertTrue(result.isEmpty());
        verify(productoRepository).findAll();
    }

    @Test
    void obtenerProductoPorId_ProductoExiste_RetornaProducto() {
        // Given
        Long productId = 1L;
        Producto producto = createProducto(productId, "Producto Test", BigDecimal.valueOf(150), "Descripción Test");

        when(productoRepository.findById(productId)).thenReturn(Optional.of(producto));

        // When
        ProductoResponse result = productoService.obtenerProductoPorId(productId);

        // Then
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Producto Test", result.getNombre());
        assertEquals(BigDecimal.valueOf(150), result.getPrecio());
        assertEquals("Descripción Test", result.getDescripcion());
        verify(productoRepository).findById(productId);
    }

    @Test
    void obtenerProductoPorId_ProductoNoExiste_LanzaExcepcion() {
        // Given
        Long productId = 999L;
        when(productoRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> productoService.obtenerProductoPorId(productId)
        );

        assertEquals("Producto no encontrado con ID: " + productId, exception.getMessage());
        verify(productoRepository).findById(productId);
    }

    @Test
    void crearProducto_RequestValido_CreaProductoExitosamente() {
        // Given
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Nuevo Producto");
        request.setPrecio(BigDecimal.valueOf(300));
        request.setDescripcion("Nueva Descripción");

        Producto productoGuardado = createProducto(1L, "Nuevo Producto", BigDecimal.valueOf(300), "Nueva Descripción");

        when(productoRepository.save(any(Producto.class))).thenReturn(productoGuardado);

        // When
        ProductoResponse result = productoService.crearProducto(request);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Nuevo Producto", result.getNombre());
        assertEquals(BigDecimal.valueOf(300), result.getPrecio());
        assertEquals("Nueva Descripción", result.getDescripcion());

        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void crearProducto_RequestConDatosMinimos_CreaProductoExitosamente() {
        // Given
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Producto Mínimo");
        request.setPrecio(BigDecimal.valueOf(50));

        Producto productoGuardado = createProducto(2L, "Producto Mínimo", BigDecimal.valueOf(50), null);

        when(productoRepository.save(any(Producto.class))).thenReturn(productoGuardado);

        // When
        ProductoResponse result = productoService.crearProducto(request);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Producto Mínimo", result.getNombre());
        assertEquals(BigDecimal.valueOf(50), result.getPrecio());
        assertNull(result.getDescripcion());

        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void crearProducto_VerificaLlamadaRepositorio() {
        // Given
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Test Producto");
        request.setPrecio(BigDecimal.valueOf(100));
        request.setDescripcion("Test Descripción");

        Producto productoGuardado = createProducto(1L, "Test Producto", BigDecimal.valueOf(100), "Test Descripción");

        when(productoRepository.save(any(Producto.class))).thenReturn(productoGuardado);

        // When
        productoService.crearProducto(request);

        // Then
        verify(productoRepository).save(argThat(producto -> 
            "Test Producto".equals(producto.getNombre()) &&
            BigDecimal.valueOf(100).equals(producto.getPrecio()) &&
            "Test Descripción".equals(producto.getDescripcion())
        ));
    }

    private Producto createProducto(Long id, String nombre, BigDecimal precio, String descripcion) {
        return Producto.builder()
            .id(id)
            .nombre(nombre)
            .precio(precio)
            .descripcion(descripcion)
            .build();
    }
}