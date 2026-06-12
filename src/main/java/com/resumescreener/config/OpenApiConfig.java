package com.resumescreener.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "AI Resume Screener API",
        version     = "1.0.0",
        description = "AI-powered resume screening and JD matching via Groq LLM (llama3-8b-8192). "
                    + "Authenticate first at POST /api/auth/login, then click 'Authorize' and paste the accessToken.",
        contact     = @Contact(name = "Resume Screener", email = "admin@resumescreener.com")
    ),
    servers  = @Server(url = "http://localhost:8080", description = "Local Development"),
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name         = "bearerAuth",
    type         = SecuritySchemeType.HTTP,
    scheme       = "bearer",
    bearerFormat = "JWT",
    in           = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // Configuration is entirely annotation-driven.
}
