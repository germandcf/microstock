package com.microstock.inventario.service;

import com.microstock.inventario.dto.InventarioEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Servicio para consumir eventos relacionados con productos
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoEventConsumer {

    private final ObjectMapper objectMapper;
    private final InventarioService inventarioService;

    /**
     * Escucha eventos de productos creados o actualizados
     *
     * @param mensaje El mensaje del evento en formato JSON
     */
    @KafkaListener(topics = "${app.kafka.topic.productos:productos-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void procesarEventoProducto(String mensaje) {
        try {
            log.info("Recibido evento de producto: {}", mensaje);

            // Convertir el mensaje JSON a un mapa
            Map<String, Object> eventoMap = objectMapper.readValue(mensaje, Map.class);
            String eventType = (String) eventoMap.get("eventType");

            // Procesar según el tipo de evento
            if ("PRODUCTO_CREADO".equals(eventType) || "PRODUCTO_ACTUALIZADO".equals(eventType)) {
                procesarProductoCreadoOActualizado(eventoMap);
            } else if ("PRODUCTO_ELIMINADO".equals(eventType)) {
                procesarProductoEliminado(eventoMap);
            }

        } catch (Exception e) {
            log.error("Error al procesar evento de producto: {}", mensaje, e);
        }
    }

    /**
     * Procesa eventos de productos creados o actualizados
     *
     * @param eventoMap El mapa con los datos del evento
     */
    private void procesarProductoCreadoOActualizado(Map<String, Object> eventoMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) eventoMap.get("data");

            Long productoId = Long.valueOf(data.get("id").toString());

            // Verificar si ya existe inventario para este producto
            // Si no existe, se podría crear un registro de inventario inicial
            log.info("Procesando producto creado/actualizado con ID: {}", productoId);

            // Aquí se podría implementar lógica adicional para sincronizar datos
            // Por ejemplo, actualizar información del producto en la base de datos de inventario

        } catch (Exception e) {
            log.error("Error al procesar producto creado/actualizado", e);
        }
    }

    /**
     * Procesa eventos de productos eliminados
     *
     * @param eventoMap El mapa con los datos del evento
     */
    private void procesarProductoEliminado(Map<String, Object> eventoMap) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) eventoMap.get("data");

            Long productoId = Long.valueOf(data.get("id").toString());

            // Eliminar o marcar como inactivo el inventario del producto eliminado
            log.info("Procesando producto eliminado con ID: {}", productoId);

            // Aquí se podría implementar lógica para manejar la eliminación del inventario
            // Por ejemplo, eliminar el registro de inventario o marcarlo como inactivo

        } catch (Exception e) {
            log.error("Error al procesar producto eliminado", e);
        }
    }
}
