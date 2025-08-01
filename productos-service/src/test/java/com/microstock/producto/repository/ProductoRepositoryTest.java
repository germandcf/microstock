package com.microstock.producto.repository;

import com.microstock.producto.model.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ProductoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void findAll_ConProductos_RetornaListaProductos() {
        Producto producto1 = createProducto("Producto 1", BigDecimal.valueOf(100), "Descripción 1");
        Producto producto2 = createProducto("Producto 2", BigDecimal.valueOf(200), "Descripción 2");
        
        entityManager.persistAndFlush(producto1);
        entityManager.persistAndFlush(producto2);

        List<Producto> productos = productoRepository.findAll();

        assertEquals(2, productos.size());
        assertTrue(productos.stream().anyMatch(p -> "Producto 1".equals(p.getNombre())));
        assertTrue(productos.stream().anyMatch(p -> "Producto 2".equals(p.getNombre())));
    }

    @Test
    void findAll_SinProductos_RetornaListaVacia() {
        List<Producto> productos = productoRepository.findAll();

        assertTrue(productos.isEmpty());
    }

    @Test
    void findById_ProductoExiste_RetornaProducto() {
        Producto producto = createProducto("Producto Test", BigDecimal.valueOf(150), "Descripción Test");
        Producto saved = entityManager.persistAndFlush(producto);

        Optional<Producto> result = productoRepository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("Producto Test", result.get().getNombre());
        assertEquals(BigDecimal.valueOf(150), result.get().getPrecio());
        assertEquals("Descripción Test", result.get().getDescripcion());
    }

    @Test
    void findById_ProductoNoExiste_RetornaEmpty() {
        Optional<Producto> result = productoRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void save_ProductoNuevo_GuardaCorrectamente() {
        Producto producto = createProducto("Nuevo Producto", BigDecimal.valueOf(300), "Nueva Descripción");

        Producto saved = productoRepository.save(producto);

        assertNotNull(saved.getId());
        assertEquals("Nuevo Producto", saved.getNombre());
        assertEquals(BigDecimal.valueOf(300), saved.getPrecio());
        assertEquals("Nueva Descripción", saved.getDescripcion());
    }

    @Test
    void save_ProductoSinDescripcion_GuardaCorrectamente() {
        Producto producto = createProducto("Producto Sin Descripción", BigDecimal.valueOf(50), null);

        Producto saved = productoRepository.save(producto);

        assertNotNull(saved.getId());
        assertEquals("Producto Sin Descripción", saved.getNombre());
        assertEquals(BigDecimal.valueOf(50), saved.getPrecio());
        assertNull(saved.getDescripcion());
    }

    @Test
    void save_ActualizarProducto_ActualizaCorrectamente() {
        Producto producto = createProducto("Producto Original", BigDecimal.valueOf(100), "Descripción Original");
        Producto saved = entityManager.persistAndFlush(producto);
        
        saved.setNombre("Producto Actualizado");
        saved.setPrecio(BigDecimal.valueOf(150));
        saved.setDescripcion("Descripción Actualizada");

        Producto updated = productoRepository.save(saved);

        assertEquals("Producto Actualizado", updated.getNombre());
        assertEquals(BigDecimal.valueOf(150), updated.getPrecio());
        assertEquals("Descripción Actualizada", updated.getDescripcion());
    }

    private Producto createProducto(String nombre, BigDecimal precio, String descripcion) {
        return Producto.builder()
            .nombre(nombre)
            .precio(precio)
            .descripcion(descripcion)
            .build();
    }
}