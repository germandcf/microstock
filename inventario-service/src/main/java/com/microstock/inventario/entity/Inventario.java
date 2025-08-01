package com.microstock.inventario.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventario {

    @Id
    @NotNull(message = "El ID del producto es obligatorio")
    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @NotNull(message = "La cantidad es obligatoria")
    @PositiveOrZero(message = "La cantidad debe ser mayor o igual a cero")
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad = 0;

    // Métodos de compatibilidad para el servicio
    public Integer getCantidadDisponible() {
        return cantidad;
    }

    public void setCantidadDisponible(Integer cantidad) {
        this.cantidad = cantidad;
    }
}