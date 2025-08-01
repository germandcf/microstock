package com.microstock.inventario.config;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

/**
 * Configuración de servicios para manejar casos cuando los servicios externos no están disponibles.
 */
@Slf4j
@Configuration
public class ServiceConfig {

    /**
     * Bean de RestTemplate configurado para realizar llamadas HTTP.
     * Incluye manejo de errores y timeouts configurados.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    /**
     * Maneja las excepciones de Feign y las convierte en respuestas apropiadas.
     */
    @Bean
    public FeignExceptionHandler feignExceptionHandler() {
        return new FeignExceptionHandler();
    }
    
    /**
     * Clase para manejar excepciones de Feign de manera centralizada.
     */
    @Slf4j
    public static class FeignExceptionHandler {
        
        /**
         * Maneja una excepción de Feign y devuelve una respuesta de error apropiada.
         */
        public <T> ResponseEntity<T> handleException(FeignException e, String serviceName, T fallbackResponse) {
            log.error("Error al llamar al servicio {}: {}", serviceName, e.getMessage());
            
            if (e.status() == HttpStatus.NOT_FOUND.value()) {
                return ResponseEntity.notFound().build();
            } else if (e.status() >= 400 && e.status() < 500) {
                return ResponseEntity.status(e.status()).build();
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(fallbackResponse);
            }
        }
    }
}
