package com.microstock.inventario.dto;

import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
public class ActualizarInventarioRequest {
    @Valid
    @NotNull(message = "El campo 'data' es requerido")
    private RequestData data;

    @Data
    public static class RequestData {
        @Valid
        @NotNull(message = "El campo 'attributes' es requerido")
        private Attributes attributes;
    }

    @Data
    public static class Attributes {
        @Positive(message = "La cantidad debe ser un número positivo")
        @NotNull(message = "El campo 'quantity' es requerido")
        private Integer quantity;
    }
}