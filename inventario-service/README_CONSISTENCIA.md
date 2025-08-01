# Consistencia de Datos entre Microservicios

Este documento describe la implementación para mantener la consistencia de datos entre el microservicio de productos y el microservicio de inventario.

## Arquitectura General

La solución se basa en una arquitectura de microservicios que utiliza los siguientes patrones:

1. **Comunicación síncrona**: Utilizando Feign Client para llamadas directas entre servicios.
2. **Comunicación asíncrona**: Utilizando Apache Kafka para eventos de dominio.
3. **Patrón Circuit Breaker**: Utilizando Resilience4j para manejar fallos en la comunicación.

## Componentes Clave

### 1. ProductosClient

Cliente Feign que permite al microservicio de inventario comunicarse con el microservicio de productos.

**Funcionalidades:**
- Obtener detalles de un producto por ID
- Validar si un producto existe
- Validar si múltiples productos existen

**Características de resiliencia:**
- Circuit Breaker para evitar cascadas de fallos
- Reintentos automáticos para operaciones transitorias
- Fallback para manejar casos de error

### 2. InventarioEventService

Servicio responsable de emitir eventos relacionados con el inventario.

**Eventos emitidos:**
- `INVENTARIO_ACTUALIZADO`: Cuando se actualiza el inventario de un producto
- `COMPRA_REALIZADA`: Cuando se realiza una compra de un producto

### 3. ProductoEventConsumer

Servicio que consume eventos relacionados con productos desde el microservicio de productos.

**Eventos consumidos:**
- `PRODUCTO_CREADO`: Cuando se crea un nuevo producto
- `PRODUCTO_ACTUALIZADO`: Cuando se actualiza un producto
- `PRODUCTO_ELIMINADO`: Cuando se elimina un producto

## Flujo de Consistencia de Datos

### 1. Actualización de Inventario

1. El microservicio de inventario recibe una solicitud para actualizar el inventario de un producto.
2. Antes de realizar la actualización, verifica que el producto exista mediante una llamada síncrona al microservicio de productos.
3. Si el producto existe, actualiza el inventario en su base de datos.
4. Emite un evento `INVENTARIO_ACTUALIZADO` a Kafka.
5. El microservicio de productos (si está suscrito) puede consumir este evento para actualizar su estado si es necesario.

### 2. Realización de Compras

1. El microservicio de inventario recibe una solicitud para realizar una compra.
2. Verifica que el producto exista mediante una llamada síncrona al microservicio de productos.
3. Obtiene el precio actual del producto desde el microservicio de productos.
4. Verifica que haya stock suficiente.
5. Si hay stock, actualiza el inventario y registra la compra.
6. Emite un evento `COMPRA_REALIZADA` a Kafka.
7. El microservicio de productos (si está suscrito) puede consumir este evento para actualizar su estado si es necesario.

### 3. Sincronización desde Productos

1. Cuando el microservicio de productos crea, actualiza o elimina un producto, emite un evento correspondiente.
2. El microservicio de inventario consume estos eventos a través de `ProductoEventConsumer`.
3. Según el tipo de evento, realiza acciones apropiadas:
   - Para `PRODUCTO_CREADO`: Puede crear un registro de inventario inicial.
   - Para `PRODUCTO_ACTUALIZADO`: Puede actualizar información relevante del producto.
   - Para `PRODUCTO_ELIMINADO`: Puede eliminar o marcar como inactivo el inventario del producto.

## Configuración

### Kafka

La configuración de Kafka se encuentra en `application.properties`:

```properties
# Configuración de Kafka
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.consumer.group-id=inventario-service
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.properties.spring.json.trusted.packages=*

# Tópicos de Kafka
app.kafka.topic.inventario=inventario-events
app.kafka.topic.productos=productos-events
```

### Servicio de Productos

La configuración para comunicarse con el microservicio de productos:

```properties
# API Key para el servicio de productos
app.productos-service.api-key=productos-secret-key
app.productos-service.url=http://localhost:8081
```

## Consideraciones de Diseño

1. **Transaccionalidad**: Las operaciones críticas están anotadas con `@Transactional` para garantizar la integridad de los datos.
2. **Resiliencia**: Se implementa Circuit Breaker y reintentos para manejar fallos en la comunicación entre servicios.
3. **Eventos asíncronos**: Los eventos se envían de forma asíncrona para no bloquear las operaciones principales.
4. **Consistencia eventual**: Se utiliza el patrón de consistencia eventual a través de eventos para mantener sincronizados los datos entre servicios.

## Mejoras Futuras

1. **Implementar patrón Saga**: Para operaciones que abarcan múltiples servicios y requieren transacciones distribuidas.
2. **Agregar caché**: Para reducir la carga en el microservicio de productos.
3. **Implementar retry con backoff exponencial**: Para manejar mejor las recuperaciones de fallos.
4. **Agregar métricas y monitoreo**: Para supervisar la salud de la comunicación entre servicios.
