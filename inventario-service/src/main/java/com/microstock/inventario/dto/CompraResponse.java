package com.microstock.inventario.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraResponse {

    private CompraData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompraData {
        private String type;
        private String id;
        private CompraAttributes attributes;
        private ProductoResponse.ProductoData producto;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompraAttributes {
        private Long productoId;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal precioTotal;
        private LocalDateTime fechaCompra;
    }
}