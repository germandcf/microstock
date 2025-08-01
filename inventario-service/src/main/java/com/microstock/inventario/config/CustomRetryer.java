
package com.microstock.inventario.config;

import feign.RetryableException;
import feign.Retryer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

/**
 * Implementación personalizada de Retryer para Feign con manejo de timeout y reintentos exponenciales.
 */
@Slf4j
public class CustomRetryer implements Retryer {

    private final int maxAttempts;
    private final long initialInterval;
    private final double multiplier;
    private final long maxInterval;
    private int attempt;
    private long sleptForMillis;

    public CustomRetryer() {
        this(2000, 3, 2, 10000); // Valores por defecto: 2s, 3 intentos, multiplicador 2, máximo 10s
    }

    public CustomRetryer(long initialInterval, int maxAttempts, double multiplier, long maxInterval) {
        this.initialInterval = initialInterval;
        this.maxAttempts = maxAttempts;
        this.multiplier = multiplier;
        this.maxInterval = maxInterval;
        this.attempt = 1;
        this.sleptForMillis = 0;
    }

    @Override
    public void continueOrPropagate(RetryableException e) {
        if (attempt++ >= maxAttempts) {
            log.error("Se alcanzó el máximo número de reintentos ({}) para la petición. Error final: {}", 
                     maxAttempts, e.getMessage());
            throw e;
        }

        long interval = calculateInterval();
        log.warn("Intento {} de {}. Reintentando en {} ms. Error: {}", 
                attempt - 1, maxAttempts, interval, e.getMessage());

        try {
            Thread.sleep(interval);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            throw e;
        }
        sleptForMillis += interval;
    }

    private long calculateInterval() {
        long interval = (long) (initialInterval * Math.pow(multiplier, attempt - 1));
        return Math.min(interval, maxInterval);
    }

    @Override
    public Retryer clone() {
        return new CustomRetryer(initialInterval, maxAttempts, multiplier, maxInterval);
    }
}
