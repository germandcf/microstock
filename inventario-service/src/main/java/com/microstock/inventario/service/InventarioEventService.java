package com.microstock.inventario.service;

import com.microstock.inventario.dto.InventarioEvent;
import com.microstock.inventario.entity.Inventario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para emitir eventos relacionados con el inventario
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventarioEventService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.inventario:inventario-events}")
    private String inventarioTopic;

    /**
     * Emite un evento cuando el inventario de un producto es actualizado
     * 
     * @param inventario El inventario actualizado
     * @param cantidadAnterior La cantidad antes de la actualización
     */
    public void emitirInventarioActualizado(Inventario inventario, int cantidadAnterior) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("productoId", inventario.getProductoId());
            eventData.put("cantidadAnterior", cantidadAnterior);
            eventData.put("cantidadNueva", inventario.getCantidad());
            eventData.put("timestamp", LocalDateTime.now());

            InventarioEvent event = InventarioEvent.builder()
                    .eventType("INVENTARIO_ACTUALIZADO")
                    .timestamp(LocalDateTime.now())
                    .data(eventData)
                    .build();

            // Enviar evento a Kafka
            kafkaTemplate.send(inventarioTopic, event);
            log.info("Evento de inventario actualizado enviado a Kafka para el producto: {}", inventario.getProductoId());
        } catch (Exception e) {
            log.error("Error al emitir evento de inventario actualizado para el producto: " + inventario.getProductoId(), e);
        }
    }

    /**
     * Emite un evento cuando se realiza una compra
     * 
     * @param productoId ID del producto comprado
     * @param cantidad Cantidad comprada
     * @param precioTotal Precio total de la compra
     */
    public void emitirCompraRealizada(Long productoId, int cantidad, java.math.BigDecimal precioTotal) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("productoId", productoId);
            eventData.put("cantidad", cantidad);
            eventData.put("precioTotal", precioTotal);
            eventData.put("timestamp", LocalDateTime.now());

            InventarioEvent event = InventarioEvent.builder()
                    .eventType("COMPRA_REALIZADA")
                    .timestamp(LocalDateTime.now())
                    .data(eventData)
                    .build();

            // Enviar evento a Kafka
            kafkaTemplate.send(inventarioTopic, event);
            log.info("Evento de compra realizada enviado a Kafka para el producto: {}", productoId);
        } catch (Exception e) {
            log.error("Error al emitir evento de compra realizada para el producto: " + productoId, e);
        }
    }
}