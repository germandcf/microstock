package com.microstock.inventario.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventarioResponse {
    private InventarioData data;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventarioData {
        private String type;
        private String id;
        private InventarioAttributes attributes;
        private ProductoResponse.ProductoData producto;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventarioAttributes {
        private Long productoId;
        private Integer cantidad;
    }
}