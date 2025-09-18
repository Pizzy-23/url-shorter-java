package com.pizzy.url_shorter.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "URL Shortener API",
                version = "1.0",
                description = "API para encurtamento e gerenciamento de URLs com autenticação JWT e contador de cliques.",
                contact = @Contact(
                        name = "Pizzy :)", 
                        url = "https://github.com/Pizzy-23/url-shorter" // Seu link do GitHub
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "http://www.apache.org/licenses/LICENSE-2.0.html"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor de Desenvolvimento Local")
        }
)
@SecurityScheme(
        name = "bearerAuth", 
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT authentication using Bearer Token. Format: `Bearer <your_token>`"
)
public class OpenApiConfig {
}