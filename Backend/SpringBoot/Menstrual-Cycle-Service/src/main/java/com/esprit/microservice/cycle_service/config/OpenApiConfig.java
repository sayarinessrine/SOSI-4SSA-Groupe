package com.esprit.microservice.cycle_service.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Documentation OpenAPI du service Cycle.
 * Elle est publiee par la Gateway (http://localhost:8087/swagger-ui.html) : les tests "Try it out"
 * passent donc par la Gateway avec un jeton Keycloak (bouton Authorize, schema bearer).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cycleOpenApi(@Value("${gateway.public-url:http://localhost:8087}") String gatewayUrl) {
        return new OpenAPI()
                .info(new Info()
                        .title("Cycle Service API")
                        .version("1.0")
                        .description("Cycles menstruels, symptomes, predictions et centres d'aide. "
                                + "Lecture : roles user et admin. Ecriture : role admin."))
                .servers(List.of(new Server().url(gatewayUrl).description("API Gateway")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
