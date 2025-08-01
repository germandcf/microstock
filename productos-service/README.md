# Productos Service

Microservicio para la gestión de productos.

## Características

- Crear un nuevo producto
- Obtener un producto específico por ID
- Listar todos los productos

## Requisitos

- Java 8
- Maven 3.8.4 o superior
- Docker y Docker Compose (opcional, para despliegue en contenedor)
- MySQL 8.0 o superior (solo si no usas Docker)

## Configuración

### Configuración Local (sin Docker)

1. Asegúrate de tener MySQL 8.0+ instalado y en ejecución
2. Crea una base de datos llamada `inventario_db`
3. Configura el usuario y contraseña en `src/main/resources/application.properties` si es necesario

### Configuración con Docker

El archivo `docker-compose.yml` ya está configurado con todo lo necesario.

## Ejecución local

### Con Maven

```bash
mvn spring-boot:run
```

### Construir y ejecutar con Maven

```bash
mvn clean package
java -jar target/productos-service-1.0.0.jar
```

## Desplegar con Docker Compose

```bash
# Construir y levantar los contenedores
docker-compose up --build

# Para ejecutar en segundo plano
docker-compose up -d

# Ver logs
docker-compose logs -f

# Detener los contenedores
docker-compose down

# Detener y eliminar volúmenes
docker-compose down -v

## API Endpoints

- `GET /api/productos` - Obtener todos los productos
- `GET /api/productos/{id}` - Obtener un producto por ID
- `POST /api/productos` - Crear un nuevo producto

## Base de datos MySQL

La aplicación utiliza MySQL 8.0. Las credenciales por defecto son:

- Host: localhost
- Puerto: 3306
- Base de datos: inventario_db
- Usuario: user
- Contraseña: password

Puedes conectarte usando cualquier cliente MySQL como MySQL Workbench o DBeaver.
