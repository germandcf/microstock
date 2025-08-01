package com.microstock.producto.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class MicroserviceClientImpl implements IMicroserviceClient {

    private final WebClient webClient;
    private static final Logger logger = LoggerFactory.getLogger(MicroserviceClientImpl.class);

    @Autowired
    public MicroserviceClientImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    // Ejemplo de método para obtener datos del otro microservicio
    public Mono<String> obtenerDatos() {
        // Usamos un ID de producto de ejemplo para probar el endpoint
        Long productId = 1L;
        // Cambiamos el endpoint para que coincida con la estructura esperada por el microservicio de inventario
        String endpoint = "/api/v1/inventario/producto/" + productId;
        String fullUrl = "http://localhost:8082" + endpoint;
        logger.info("Intentando obtener datos del inventario del producto con ID {} en: {}", productId, fullUrl);

        return webClient.get()
                .uri(uriBuilder -> {
                    logger.info("Construyendo URI con endpoint: {}", endpoint);
                    return uriBuilder.path(endpoint).build();
                })
                .exchangeToMono(response -> {
                    logger.info("Recibida respuesta con código de estado: {}", response.statusCode());
                    return handleResponse(response);
                })
                .doOnError(error -> logger.error("Error en la comunicación con el microservicio de inventario: {}", error.getMessage()));
    }

    // Método para simular una compra
    public Mono<String> realizarCompra(Long productId, Integer cantidad) {
        // Cambiamos el endpoint para que coincida con la estructura esperada por el microservicio de inventario
        String endpoint = "/api/v1/inventario/compras";
        String fullUrl = "http://localhost:8082" + endpoint;
        logger.info("Intentando realizar compra del producto con ID {}, cantidad {} en: {}", productId, cantidad, fullUrl);

        // Crear el cuerpo de la petición
        String requestBody = String.format("{\"quantity\": %d}", cantidad);

        return webClient.post()
                .uri(endpoint)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .exchangeToMono(this::handleResponse)
                .doOnError(error -> logger.error("Error al realizar la compra: {}", error.getMessage()));
    }

    private Mono<String> handleResponse(ClientResponse response) {
        logger.info("Recibida respuesta del microservicio externo con código de estado: {}", response.statusCode());

        // Log de las cabeceras para depuración
        response.headers().asHttpHeaders().forEach((name, values) ->
            logger.debug("Cabecera {}: {}", name, values));

        if (response.statusCode().is2xxSuccessful()) {
            logger.info("Respuesta exitosa del microservicio externo");
            return response.bodyToMono(String.class);
        } else {
            logger.warn("Respuesta no exitosa del microservicio externo. Código: {}", response.statusCode());

            // Intentar obtener el cuerpo de la respuesta para más detalles
            return response.bodyToMono(String.class)
                    .defaultIfEmpty("Error: " + response.statusCode() + " - No se recibió cuerpo en la respuesta");
        }
    }

    // Ejemplo de método para enviar datos al otro microservicio
    public Mono<String> enviarDatos(Object datos) {
        return webClient.post()
                .uri("/")  // Endpoint raíz por defecto
                .bodyValue(datos)
                .retrieve()
                .bodyToMono(String.class);
    }

    // Puedes agregar más métodos según los endpoints que necesites consumir
    // del microservicio en http://localhost:8082/swagger-ui/index.html
}