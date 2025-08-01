package com.microstock.inventario.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventarioRequest {

    @NotNull(message = "Los datos del inventario son obligatorios")
    @Valid
    private InventarioData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventarioData {
        private String type;
        private InventarioAttributes attributes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventarioAttributes {
        private Integer quantity;
    }
}