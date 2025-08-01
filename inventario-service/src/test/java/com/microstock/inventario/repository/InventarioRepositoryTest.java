package com.microstock.inventario.repository;

import com.microstock.inventario.entity.Inventario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class InventarioRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Test
    void findByProductoId_ProductoExiste_RetornaInventario() {
        Long productId = 100L;
        Inventario inventario = new Inventario();
        inventario.setProductoId(productId);
        inventario.setCantidad(10);
        
        entityManager.persistAndFlush(inventario);

        Optional<Inventario> result = inventarioRepository.findByProductoId(productId);

        assertTrue(result.isPresent());
        assertEquals(productId, result.get().getProductoId());
        assertEquals(10, result.get().getCantidad());
    }

    @Test
    void findByProductoId_ProductoNoExiste_RetornaEmpty() {
        Long productId = 999L;

        Optional<Inventario> result = inventarioRepository.findByProductoId(productId);

        assertFalse(result.isPresent());
    }

    @Test
    void save_InventarioNuevo_GuardaCorrectamente() {
        Inventario inventario = new Inventario();
        inventario.setProductoId(200L);
        inventario.setCantidad(5);

        Inventario saved = inventarioRepository.save(inventario);

        assertNotNull(saved.getProductoId());
        assertEquals(200L, saved.getProductoId());
        assertEquals(5, saved.getCantidad());
    }

    @Test
    void save_ActualizarInventario_ActualizaCorrectamente() {
        Inventario inventario = new Inventario();
        inventario.setProductoId(300L);
        inventario.setCantidad(15);
        
        Inventario saved = entityManager.persistAndFlush(inventario);
        saved.setCantidad(20);

        Inventario updated = inventarioRepository.save(saved);

        assertEquals(20, updated.getCantidad());
        assertEquals(300L, updated.getProductoId());
    }
}