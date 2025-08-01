package com.microstock.producto.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(ApiKeyInterceptor.class);

    @Value("${app.api.key}")
    private String apiKey;

    @Value("${app.api.key.header}")
    private String apiKeyHeader;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Permitir peticiones OPTIONS (para CORS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Obtener la API Key del header
        String requestApiKey = request.getHeader(apiKeyHeader);

        logger.debug("Validando API Key en header: {}", apiKeyHeader);

        // Validar que la API Key sea correcta
        if (requestApiKey == null || !requestApiKey.equals(apiKey)) {
            logger.warn("API Key inválida o ausente en la petición");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "API Key inválida o ausente");
            return false;
        }

        logger.debug("API Key validada correctamente");
        return true;
    }
}