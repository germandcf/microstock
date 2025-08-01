package com.microstock.inventario.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompraRequest {

    @NotNull(message = "Los datos de la compra son obligatorios")
    @Valid
    private CompraData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompraData {
        private String type;
        private CompraAttributes attributes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompraAttributes {
        private Long productId;
        private Integer quantity;
    }
}