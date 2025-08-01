package com.microstock.inventario.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para la respuesta de un producto.
 * Sigue el estándar JSON:API para la estructura de la respuesta.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta con los detalles de un producto")
public class ProductoResponse {
    
    @Schema(description = "Datos del producto")
    private ProductoData data;
    
    /**
     * Clase interna que representa los datos del producto en la respuesta.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Datos del producto")
    public static class ProductoData {
        
        @NotBlank(message = "El tipo de recurso es obligatorio")
        @Schema(description = "Tipo de recurso, siempre 'productos'", example = "productos", required = true)
        private String type;
        
        @NotBlank(message = "El ID del producto es obligatorio")
        @Schema(description = "Identificador único del producto", example = "123", required = true)
        private String id;
        
        @Schema(description = "Atributos del producto")
        private ProductoAttributes attributes;
        
        @Schema(description = "Enlaces relacionados con el recurso")
        private Object links;
        
        @Schema(description = "Relaciones con otros recursos")
        private Object relationships;
    }
    
    /**
     * Clase interna que representa los atributos de un producto.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Atributos de un producto")
    public static class ProductoAttributes {
        
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Schema(description = "Nombre del producto", example = "Laptop Gamer Pro", required = true)
        private String nombre;
        
        // Alias para compatibilidad con código existente
        public String getName() {
            return nombre;
        }
        
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que cero")
        @Schema(description = "Precio del producto", example = "1299.99", required = true)
        private BigDecimal precio;
        
        // Alias para compatibilidad con código existente
        public BigDecimal getPrice() {
            return precio;
        }
        
        @Schema(description = "Descripción detallada del producto", 
                example = "Laptop de alto rendimiento para juegos con tarjeta gráfica dedicada")
        private String descripcion;
        
        @NotBlank(message = "El SKU es obligatorio")
        @Schema(description = "Código SKU único del producto", example = "LP-GM-001", required = true)
        private String sku;
        
        @PositiveOrZero(message = "El stock disponible no puede ser negativo")
        @Schema(description = "Cantidad disponible en inventario", example = "15")
        private Integer stockDisponible;
        
        @Schema(description = "Indica si el producto está activo", example = "true")
        private Boolean activo;
        
        @Schema(description = "Fecha de creación del producto")
        private LocalDateTime fechaCreacion;
        
        @Schema(description = "Fecha de la última actualización del producto")
        private LocalDateTime fechaActualizacion;
        
        @Schema(description = "Categorías a las que pertenece el producto")
        private String[] categorias;
        
        @Schema(description = "URL de la imagen principal del producto")
        private String imagenUrl;
    }
    
    /**
     * Método de fábrica para crear una respuesta de error.
     *
     * @param mensaje el mensaje de error
     * @return una respuesta de error
     */
    public static ProductoResponse crearError(String mensaje) {
        return ProductoResponse.builder()
                .data(ProductoData.builder()
                        .type("error")
                        .attributes(ProductoAttributes.builder()
                                .nombre("Error")
                                .descripcion(mensaje)
                                .build())
                        .build())
                .build();
    }
}