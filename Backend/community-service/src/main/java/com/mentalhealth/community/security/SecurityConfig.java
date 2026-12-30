package com.mentalhealth.community.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Le service vérifie lui-même le jeton, en plus de la Gateway :
 * même un appel direct sur le port 8089 est refusé sans jeton valide.
 */
@Configuration
public class SecurityConfig {

    private final HandlerExceptionResolver erreurs;

    public SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver erreurs) {
        this.erreurs = erreurs;
    }

    @Bean
    public SecurityFilterChain securite(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // API sans cookie ni session : pas de risque CSRF
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Documentation et état du service : publics
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/actuator/**").hasRole("admin")
                        // Tout le monde peut signaler, seul un administrateur voit et traite les signalements
                        .requestMatchers(HttpMethod.POST, "/api/reports").hasAnyRole("user", "admin")
                        .requestMatchers("/api/reports/**").hasRole("admin")
                        .requestMatchers("/api/**").hasAnyRole("user", "admin")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(lecteurDuJeton()))
                        // 401 et 403 passent par GlobalExceptionHandler, pour avoir le même format que les autres erreurs
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
                            erreurs.resolveException(req, res, null, e);
                        })
                        .accessDeniedHandler((req, res, e) -> erreurs.resolveException(req, res, null, e)))
                .build();
    }

    private JwtAuthenticationConverter lecteurDuJeton() {
        JwtAuthenticationConverter lecteur = new JwtAuthenticationConverter();
        lecteur.setPrincipalClaimName("preferred_username");
        lecteur.setJwtGrantedAuthoritiesConverter(SecurityConfig::roles);
        return lecteur;
    }

    /** Rôles Keycloak du client api-gateway : resource_access.api-gateway.roles (comme dans la Gateway). */
    private static Collection<GrantedAuthority> roles(Jwt jwt) {
        Map<String, Object> clients = jwt.getClaim("resource_access");
        if (clients == null || !(clients.get("api-gateway") instanceof Map<?, ?> client)
                || !(client.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream().<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
    }
}
