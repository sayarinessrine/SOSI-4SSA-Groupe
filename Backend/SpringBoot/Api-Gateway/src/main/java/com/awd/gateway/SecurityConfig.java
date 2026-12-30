package com.awd.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers("/eureka/**").permitAll()
                        // Documentation OpenAPI / Swagger UI publiee par la Gateway (les appels "Try it out" exigent le jeton)
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**", "/docs/**").permitAll()
                        // Service bien-etre : un utilisateur peut remplir son questionnaire et supprimer SES analyses
                        .pathMatchers("/api/bien-etre/**").hasAnyRole("user", "admin")
                        // Service medical : un utilisateur peut prendre et annuler ses rendez-vous
                        .pathMatchers("/api/rendez-vous/**").hasAnyRole("user", "admin")
                        // Service communaute : un utilisateur cree et rejoint des groupes, publie, commente et reagit
                        .pathMatchers("/api/groups/**", "/api/posts/**").hasAnyRole("user", "admin")
                        // Tout le monde peut signaler une publication, seul un admin voit et traite les signalements
                        .pathMatchers(HttpMethod.POST, "/api/reports").hasAnyRole("user", "admin")
                        .pathMatchers("/api/reports/**").hasRole("admin")
                        .pathMatchers(HttpMethod.GET, "/api/**").hasAnyRole("user", "admin")
                        .pathMatchers("/api/**").hasRole("admin")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter())))
                .build();
    }

    @Bean
    public ReactiveJwtAuthenticationConverter jwtConverter() {
        var conv = new ReactiveJwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> res = jwt.getClaim("resource_access");
            if (res == null || !(res.get("api-gateway") instanceof Map<?, ?> client)) {
                return Flux.empty();
            }
            Object roles = client.get("roles");
            if (!(roles instanceof List<?> list)) {
                return Flux.empty();
            }
            return Flux.fromIterable(list)
                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r));
        });
        return conv;
    }
}
