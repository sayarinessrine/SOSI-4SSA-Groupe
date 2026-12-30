package com.mentalhealth.community.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Documentation OpenAPI, publiée par la Gateway : http://localhost:8087/swagger-ui.html (choisir "Community Service").
 * Le serveur déclaré est la Gateway : "Try it out" passe donc par elle, avec le jeton collé dans "Authorize".
 */
@Configuration
public class OpenApiConfig {

    /** Titre de chaque erreur, comme dans GlobalExceptionHandler. */
    private static final Map<String, String> TITRES = Map.of(
            "400", "Données invalides",
            "403", "Action refusée",
            "404", "Ressource introuvable",
            "409", "Action impossible",
            "422", "Contenu refusé");

    @Bean
    public OpenAPI documentation(@Value("${gateway.public-url}") String gateway) {
        Schema<?> erreur = new ObjectSchema()
                .description("Erreur au format Problem Details (RFC 9457)")
                .addProperty("title", new StringSchema().example("Action impossible"))
                .addProperty("status", new IntegerSchema().example(409))
                .addProperty("detail", new StringSchema().example("Vous êtes déjà membre de ce groupe"))
                .addProperty("instance", new StringSchema().example("/api/groups/677283f1a5c0de0011223344/join"));

        return new OpenAPI()
                .info(new Info()
                        .title("Community Service API")
                        .version("2.0")
                        .description("Groupes de soutien, publications, commentaires, réactions et modération. "
                                + "Rôles user et admin ; le traitement des signalements est réservé au rôle admin."))
                .servers(List.of(new Server().url(gateway).description("API Gateway")))
                .components(new Components()
                        .addSchemas("Erreur", erreur)
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    /**
     * Les erreurs ont toutes le même format (schéma Erreur), avec un exemple adapté à leur code.
     * Exception : le 401 est renvoyé par la Gateway, sans corps.
     */
    @Bean
    public OperationCustomizer formatDesErreurs() {
        return (operation, methode) -> {
            operation.getResponses().forEach((code, reponse) -> {
                if (code.equals("401")) {
                    reponse.setContent(null);
                } else if (TITRES.containsKey(code)) {
                    Map<String, Object> exemple = new LinkedHashMap<>();
                    exemple.put("title", TITRES.get(code));
                    exemple.put("status", Integer.valueOf(code));
                    exemple.put("detail", reponse.getDescription());
                    reponse.setContent(new Content().addMediaType("application/problem+json", new MediaType()
                            .schema(new Schema<>().$ref("#/components/schemas/Erreur"))
                            .example(exemple)));
                }
            });
            return operation;
        };
    }
}
