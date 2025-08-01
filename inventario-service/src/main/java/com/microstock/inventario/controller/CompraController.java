package com.microstock.inventario.controller;

import com.microstock.inventario.entity.Inventario;
import com.microstock.inventario.entity.Compra;
import com.microstock.inventario.repository.InventarioRepository;
import com.microstock.inventario.repository.CompraRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventario")
@RequiredArgsConstructor
@Tag(name = "Compras", description = "API para realizar compras y actualizar inventario")
public class CompraController {

    private final InventarioRepository inventarioRepository;
    private final CompraRepository compraRepository;

    @Operation(summary = "Realizar compra")
    @PostMapping("/compras")
    public ResponseEntity<?> realizarCompra(@RequestBody Map<String, Object> request) {
        Integer quantity = (Integer) request.get("quantity");
        Long productId = 1L; // Por defecto producto 1
        
        // Buscar inventario del producto
        Inventario inventario = inventarioRepository.findByProductoId(productId)
                .orElse(null);
                
        if (inventario == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (inventario.getCantidad() < quantity) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Stock insuficiente"));
        }
        
        // Actualizar inventario
        inventario.setCantidad(inventario.getCantidad() - quantity);
        inventarioRepository.save(inventario);
        
        // Crear registro de compra
        Compra compra = new Compra();
        compra.setProductoId(productId);
        compra.setCantidad(quantity);
        compra.setFechaCompra(LocalDateTime.now());
        compra.setPrecioTotal(java.math.BigDecimal.valueOf(100.0 * quantity)); // Precio fijo de 100 por unidad
        compraRepository.save(compra);
        
        return ResponseEntity.ok(Map.of(
                "message", "Compra realizada exitosamente",
                "productId", productId,
                "cantidad", quantity,
                "stockRestante", inventario.getCantidad()
        ));
    }
}