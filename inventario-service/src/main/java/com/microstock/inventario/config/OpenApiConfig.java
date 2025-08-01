package com.microstock.inventario.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Collections;

/**
 * Configuración de OpenAPI para la documentación de la API.
 * Proporciona documentación interactiva de la API con Swagger UI.
 */
@Configuration
@Profile("!test") // No cargar en pruebas
public class OpenApiConfig {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${server.port:8080}")
    private int serverPort;

    /**
     * Configura la información general de la API.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "apiKey";
        
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(
                    new Components()
                        .addSecuritySchemes(securitySchemeName,
                            new SecurityScheme()
                                .name("X-API-KEY")
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .description("Clave API para autenticación")
                        )
                )
                .servers(Collections.singletonList(createServer()))
                .info(new Info()
                        .title("API de Gestión de Inventario")
                        .version("1.0.0")
                        .description("""
                            <h2>API RESTful para la gestión de inventario de productos</h2>
                            <p>Esta API permite gestionar el inventario de productos, incluyendo:</p>
                            <ul>
                                <li>Consulta de productos y existencias</li>
                                <li>Actualización de niveles de inventario</li>
                                <li>Gestión de movimientos de inventario</li>
                                <li>Integración con otros servicios</li>
                            </ul>
                            <p><strong>Ambiente:</strong> %s</p>
                            """.formatted(activeProfile.toUpperCase()))
                        .contact(new Contact()
                                .name("Equipo de Soporte")
                                .email("soporte@microstock.com")
                                .url("https://soporte.microstock.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0"))
                        .termsOfService("https://microstock.com/terminos"));
    }

    /**
     * Crea la configuración del servidor según el perfil activo.
     */
    private Server createServer() {
        Server server = new Server();
        
        if ("prod".equals(activeProfile)) {
            server.setUrl("https://api.microstock.com");
            server.setDescription("Servidor de Producción");
        } else if ("staging".equals(activeProfile)) {
            server.setUrl("https://staging.api.microstock.com");
            server.setDescription("Servidor de Pruebas (Staging)");
        } else {
            server.setUrl(String.format("http://localhost:%d", serverPort));
            server.setDescription("Servidor Local de Desarrollo");
        }
        
        return server;
    }

    /**
     * Configura la documentación para los endpoints públicos de la API.
     */
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("inventario-public")
                .pathsToMatch(
                    "/api/v1/inventory/**",
                    "/api/v1/productos/**"
                )
                .addOpenApiCustomizer(openApi -> {
                    openApi.getInfo().setTitle("API Pública de Inventario");
                })
                .build();
    }

    /**
     * Configura la documentación para los endpoints de administración.
     */
    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("inventario-admin")
                .pathsToMatch(
                    "/api/v1/admin/inventory/**",
                    "/api/v1/admin/productos/**"
                )
                .addOpenApiCustomizer(openApi -> {
                    openApi.getInfo().setTitle("API de Administración de Inventario");
                })
                .build();
    }

    /**
     * Configura la documentación para los endpoints de Actuator.
     */
    @Bean
    public GroupedOpenApi actuatorApi() {
        return GroupedOpenApi.builder()
                .group("actuator")
                .pathsToMatch(
                    "/actuator/health",
                    "/actuator/info",
                    "/actuator/metrics"
                )
                .addOpenApiCustomizer(openApi -> {
                    openApi.getInfo().setTitle("API de Monitoreo (Actuator)");
                })
                .build();
    }
}