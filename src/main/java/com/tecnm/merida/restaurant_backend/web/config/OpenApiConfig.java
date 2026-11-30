package com.tecnm.merida.restaurant_backend.web.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Restaurant API",
                version = "1.0",
                description = "API REST Segura y Documentada para Gestión de Mesas, Platillos y Pedidos (Maestro-Detalle) con JWT"
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
public class OpenApiConfig {
}