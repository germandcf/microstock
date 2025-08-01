package com.microstock.producto.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public interface IMicroserviceClient {

    // Métodos para comunicarnos con el microservicio de inventario
    Mono<String> obtenerDatos();

    // Método para realizar una compra
    Mono<String> realizarCompra(Long productId, Integer cantidad);

    // Puedes agregar más métodos según los endpoints que necesites consumir
    // del microservicio de inventario en http://localhost:8082
}
