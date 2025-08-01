package com.microstock.inventario.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO para representar eventos relacionados con el inventario
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventarioEvent {

    /**
     * Tipo de evento (INVENTARIO_ACTUALIZADO, COMPRA_REALIZADA, etc.)
     */
    private String eventType;

    /**
     * Marca de tiempo del evento
     */
    private LocalDateTime timestamp;

    /**
     * Datos del evento
     */
    private Map<String, Object> data;
}