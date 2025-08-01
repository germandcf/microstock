package com.microstock.inventario.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;

@Slf4j
public class ApiKeyInterceptor implements HandlerInterceptor {

    private final String validApiKey;
    private static final String API_KEY_HEADER = "X-API-Key";

    public ApiKeyInterceptor(String validApiKey) {
        this.validApiKey = validApiKey;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String apiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey == null || !validApiKey.equals(apiKey)) {
            log.warn("Acceso no autorizado - API Key inválida desde IP: {}", request.getRemoteAddr());
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"API Key inválida\"}");
            return false;
        }

        return true;
    }
}