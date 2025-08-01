package com.microstock.inventario;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Pruebas de integración para la aplicación de inventario.
 */
@SpringBootTest
@ActiveProfiles("test")
class DemoApplicationTests {

    /**
     * Prueba que el contexto de la aplicación se carga correctamente.
     */
    @Test
    void contextLoads() {
        // Esta prueba verifica que el contexto de Spring se carga correctamente
    }
}
