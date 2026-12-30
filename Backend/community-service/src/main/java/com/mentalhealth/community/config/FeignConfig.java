package com.mentalhealth.community.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** À chaque appel Feign, on relaie l'identité de l'utilisateur connecté au service appelé. */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor relaisIdentite() {
        return requete -> {
            if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jeton) {
                requete.header("Authorization", "Bearer " + jeton.getToken().getTokenValue());
                requete.header("X-User-Id", jeton.getName()); // lu par le service Bien-être (Symfony)
            }
        };
    }
}
