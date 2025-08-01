package com.microstock.inventario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la solicitud de realizar una compra.
 * Sigue el estándar JSON:API para la estructura de la solicitud.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para realizar una compra de producto")
public class RealizarCompraRequest {

    @Valid
    @NotNull(message = "El campo 'data' es requerido")
    @Schema(description = "Datos de la solicitud")
    private RequestData data;

    /**
     * Clase interna que representa los datos de la solicitud.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Datos de la solicitud de compra")
    public static class RequestData {
        
        @Valid
        @NotNull(message = "El campo 'attributes' es requerido")
        @Schema(description = "Atributos de la solicitud")
        private Attributes attributes;
    }

    /**
     * Clase interna que representa los atributos de la solicitud.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Atributos de la solicitud de compra")
    public static class Attributes {
        
        @NotNull(message = "El ID del producto es obligatorio")
        @Positive(message = "El ID del producto debe ser un número positivo")
        @Schema(description = "ID único del producto a comprar", example = "1", required = true)
        private Long productId;

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser un número positivo")
        @Schema(description = "Cantidad de unidades a comprar", example = "2", required = true)
        private Integer quantity;
        
        @NotBlank(message = "El ID del cliente es obligatorio")
        @Schema(description = "Identificador único del cliente", example = "CLI-12345", required = true)
        private String clienteId;
        
        @Size(max = 255, message = "La dirección de envío no puede exceder los 255 caracteres")
        @Schema(description = "Dirección de envío para la compra", example = "Calle Falsa 123, Ciudad, País")
        private String direccionEnvio;
        
        @Email(message = "El correo electrónico debe tener un formato válido")
        @Schema(description = "Correo electrónico del cliente", example = "cliente@ejemplo.com")
        private String emailCliente;
        
        @Schema(description = "Notas adicionales para la orden de compra")
        private String notas;
    }
}