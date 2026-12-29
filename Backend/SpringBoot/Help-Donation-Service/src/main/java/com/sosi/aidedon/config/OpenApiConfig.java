package com.sosi.aidedon.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.HandlerMethod;

import java.util.Arrays;

/**
 * Swagger UI via la Gateway : http://localhost:8087/api/aide-don/swagger-ui/index.html
 * Bouton "Authorize" : coller le token JWT obtenu depuis Keycloak.
 * L'adresse du serveur est relative ("/") : "Try it out" passe donc aussi par la Gateway.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SOSI - Service Aide & Don",
                version = "2.0.0",
                description = "Contacts et alertes d'urgence, donneurs, centres et demandes de don de sang / d'organes"
        ),
        servers = @Server(url = "/", description = "Serveur courant (la Gateway)"),
        security = @SecurityRequirement(name = "keycloak")
)
@SecurityScheme(name = "keycloak", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    private static final String PROBLEME = "ProblemDetail";

    /** Décrit une seule fois le format des erreurs. */
    @Bean
    public OpenApiCustomizer schemaErreur() {
        return api -> {
            if (api.getComponents() == null) {
                api.setComponents(new Components());
            }
            api.getComponents().addSchemas(PROBLEME, new ObjectSchema()
                    .description("Erreur au format Problem Details (RFC 7807)")
                    .addProperty("title", new StringSchema().example("Ressource introuvable"))
                    .addProperty("status", new IntegerSchema().example(404))
                    .addProperty("detail", new StringSchema().example("Centre de don introuvable (id = 99)"))
                    .addProperty("instance", new StringSchema().example("/api/aide-don/centres/99")));
        };
    }

    /** Ajoute à chaque endpoint les codes d'erreur possibles, déduits de sa signature. */
    @Bean
    public OperationCustomizer codesErreur() {
        return (operation, methode) -> {
            if (!methode.hasMethodAnnotation(SecurityRequirements.class)) {
                ajouter(operation, "401", "Jeton absent, expiré ou invalide");
            }
            if (methode.hasMethodAnnotation(PreAuthorize.class)) {
                ajouter(operation, "403", "Réservé au rôle admin");
            }
            if (aParametre(methode, RequestBody.class) || aParametre(methode, RequestParam.class)) {
                ajouter(operation, "400", "Données invalides ou règle métier non respectée");
            }
            if (aParametre(methode, PathVariable.class)) {
                ajouter(operation, "404", "Ressource introuvable");
            }
            return operation;
        };
    }

    private static boolean aParametre(HandlerMethod methode, Class<? extends java.lang.annotation.Annotation> type) {
        return Arrays.stream(methode.getMethodParameters()).anyMatch(p -> p.hasParameterAnnotation(type));
    }

    private static void ajouter(Operation operation, String code, String description) {
        operation.getResponses().addApiResponse(code, new ApiResponse().description(description)
                .content(new Content().addMediaType("application/problem+json",
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + PROBLEME)))));
    }
}
