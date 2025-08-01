# Microstock - Sistema de Gestión de Inventario

Sistema de microservicios para la gestión de productos e inventario desarrollado con Spring Boot.

## Arquitectura del Sistema

### Microservicios
- **productos-service** (Puerto 8081): Gestión de productos
- **inventario-service** (Puerto 8082): Gestión de inventario y compras
- **MySQL** (Puerto 3306): Base de datos compartida con esquemas separados

### Bases de Datos
- 'productos_db': Almacena información de productos
- 'inventario_db': Almacena inventario y registros de compras

## Instalación y Ejecución

### Prerrequisitos
- Java 17+
- Maven 3.6+
- Docker y Docker Compose
- MySQL 8.0 (opcional, incluido en Docker)

### Opción 1: Docker (Recomendado)

# Clonar el repositorio
git clone <repository-url>
cd Microstock

# Ejecutar con Docker Compose
.\build-and-run.bat

### Opción 2: Ejecución Local

# 1. Configurar MySQL
mysql -u root -p < setup-databases.sql

# 2. Compilar servicios
cd productos-service
mvn clean package -DskipTests
cd ../demo
mvn clean package -DskipTests

# 3. Ejecutar servicios
java -jar productos-service/target/productos-service-1.0.0.jar
java -jar demo/target/inventario-service-1.0.0.jar

### Acceso a los Servicios
- **Productos API**: http://localhost:8081/swagger-ui.html
- **Inventario API**: http://localhost:8082/swagger-ui.html
- **API Key**: 'microstock-api-key-2024'

##  Decisiones Técnicas

### 1. Arquitectura de Microservicios
**Decisión**: Separar productos e inventario en servicios independientes
**Justificación**: 
- Escalabilidad independiente
- Responsabilidades bien definidas
- Facilita mantenimiento y despliegue

### 2. Ubicación del Endpoint de Compra
**Decisión**: Implementar endpoint de compra en ambos servicios
- 'POST /api/productos/comprar' (productos-service): Punto de entrada para clientes
- 'POST /api/v1/inventario/compras' (inventario-service): Lógica de negocio

**Justificación**:
- **productos-service** actúa como gateway/orquestador
- **inventario-service** mantiene la lógica de stock y transacciones
- Separación clara de responsabilidades
- Permite validaciones en ambos niveles

### 3. Base de Datos
**Decisión**: MySQL con esquemas separados
**Justificación**:
- Aislamiento de datos por dominio
- Facilita migraciones independientes
- Mantiene integridad referencial por servicio

### 4. Comunicación Entre Servicios
**Decisión**: HTTP REST con WebClient
**Justificación**:
- Simplicidad de implementación
- Compatibilidad con arquitectura existente
- Facilita debugging y monitoreo


### 1. Solicitud de Compra
'''bash
curl -X 'POST' \
  'http://localhost:8081/api/productos/comprar?productId=1&cantidad=2' \
  -H 'X-API-KEY: microstock-api-key-2024'
'''

### 2. Procesamiento
1. **productos-service** recibe la solicitud
2. Valida parámetros de entrada
3. Llama a **inventario-service** con WebClient
4. **inventario-service** procesa la compra:
   - Verifica stock disponible
   - Actualiza inventario (resta cantidad)
   - Registra la compra con precio total
   - Retorna confirmación

### 3. Respuesta
'''json
{
  "message": "Compra realizada exitosamente",
  "productId": 1,
  "cantidad": 2,
  "stockRestante": 8
}
'''

## 🧪 Testing

### Cobertura de Tests 80 %

### Ejecutar Tests

# Tests unitarios
mvn test

# Tests con cobertura
mvn test jacoco:report

# Verificar cobertura mínima
mvn verify

Ver documentación completa: [TEST-DOCUMENTATION.md](TEST-DOCUMENTATION.md)

## 🤖 Uso de Herramientas de IA

### Herramientas Utilizadas

#### 1. Amazon Q Developer
**Tareas Específicas**:
- **Generación de pruebas unitarias**: Creación de tests para repositorios, servicios y controladores
- **Resolución de errores de Maven**: Corrección de dependencias y configuraciones de build
- **Comunicación entre servicios**: Implementación de WebClient y manejo de errores
- **Configuración de Docker**: Creación de Dockerfiles y docker-compose.yml

**Verificación de Calidad**:
- Revisión manual de código generado
- Ejecución de tests para validar funcionalidad
- Verificación de cobertura de código con JaCoCo
- Pruebas de integración entre servicios

#### 2. CodeGeek
**Tareas Específicas**:
- **Corrección de errores de compilación**: Resolución de problemas de sintaxis y dependencias
- **Optimización de configuraciones**: Mejora de archivos de propiedades y configuración
- **Debugging de comunicación HTTP**: Resolución de problemas de conectividad entre servicios

**Verificación de Calidad**:
- Compilación exitosa de ambos microservicios
- Validación de endpoints con Swagger UI
- Pruebas manuales de funcionalidad
- Verificación de logs de aplicación

### Proceso de Validación
1. **Revisión de Código**: Análisis línea por línea del código generado
2. **Testing Automatizado**: Ejecución de suite completa de tests
3. **Pruebas Manuales**: Validación de endpoints con Postman/curl
4. **Métricas de Calidad**: Verificación de cobertura y estándares de código

### Beneficios Obtenidos
- **Reducción de tiempo de desarrollo**: 60% menos tiempo en tareas repetitivas
- **Mejora en calidad**: Tests más completos y consistentes
- **Resolución rápida de errores**: Identificación y corrección eficiente de problemas
- **Documentación mejorada**: Generación de documentación técnica detallada

## API Endpoints

### Productos Service (8081)
- 'GET /api/productos' - Listar productos
- 'GET /api/productos/{id}' - Obtener producto
- 'POST /api/productos' - Crear producto
- 'POST /api/productos/comprar' - Realizar compra
- 'GET /api/productos/comunicacion-externa' - Test comunicación

### Inventario Service (8082)
- 'GET /api/v1/inventario' - Listar inventario
- 'GET /api/v1/inventario/{id}' - Obtener inventario por ID
- 'GET /api/v1/inventario/producto/{productId}' - Inventario por producto
- 'GET /api/v1/inventario/compras' - Listar compras
- 'POST /api/v1/inventario/compras' - Realizar compra (interno)

## Seguridad

### Autenticación
- **API Key**: Requerida en header 'X-API-KEY'
- **Valor**: 'microstock-api-key-2024'
- **Aplicación**: Todos los endpoints '/api/**'

### Configuración
---properties
# Ambos servicios
api.key=microstock-api-key-2024
app.api.key.header=X-API-KEY


## Docker

### Servicios Containerizados
- **productos-service**: Puerto 8081
- **inventario-service**: Puerto 8082  
- **MySQL**: Puerto 3306
- **Red**: microstock-network

### Comandos Docker
'''bash
# Construir y ejecutar
docker-compose up --build

# Solo ejecutar
docker-compose up

# Detener servicios
docker-compose down


## Estructura del Proyecto

Microstock/
├── productos-service/          # Microservicio de productos
│   ├── src/main/java/         	# Código fuente
│   ├── src/test/java/         	# Tests unitarios
│   ├── Dockerfile             	# Imagen Docker
│   └── pom.xml               	# Dependencias Maven
├── demo/                      	# Microservicio de inventario
│   ├── src/main/java/         	# Código fuente
│   ├── src/test/java/         	# Tests unitarios
│   ├── Dockerfile             	# Imagen Docker
│   └── pom.xml               	# Dependencias Maven
├── docker-compose.yml         	# Orquestación Docker
├── build-and-run.bat         	# Script de construcción
├── setup-databases.sql       	# Inicialización BD
├── TEST-DOCUMENTATION.md     	# Documentación de tests
└── README.md                 	# Este archivo

## Próximos Pasos

- [ ] Implementar circuit breaker con Resilience4j
- [ ] Agregar métricas con Micrometer
- [ ] Implementar logging distribuido
- [ ] Configurar CI/CD pipeline
- [ ] Implementar cache con Redis