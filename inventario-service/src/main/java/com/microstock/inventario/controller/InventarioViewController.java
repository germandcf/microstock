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

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventario")
@RequiredArgsConstructor
@Tag(name = "Inventario DB", description = "API directa para consultar datos de inventario en la base de datos")
public class InventarioViewController {

    private final InventarioRepository inventarioRepository;
    private final CompraRepository compraRepository;

    @Operation(summary = "Listar todo el inventario")
    @GetMapping
    public ResponseEntity<List<Inventario>> listarInventario() {
        return ResponseEntity.ok(inventarioRepository.findAll());
    }

    @Operation(summary = "Obtener inventario por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Inventario> obtenerInventario(@PathVariable Long id) {
        return inventarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener inventario por producto")
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<Inventario> obtenerInventarioPorProducto(@PathVariable Long productoId) {
        return inventarioRepository.findByProductoId(productoId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar todas las compras")
    @GetMapping("/compras")
    public ResponseEntity<List<Compra>> listarCompras() {
        return ResponseEntity.ok(compraRepository.findAll());
    }

    @Operation(summary = "Obtener compra por ID")
    @GetMapping("/compras/{id}")
    public ResponseEntity<Compra> obtenerCompra(@PathVariable Long id) {
        return compraRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}