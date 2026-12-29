package com.awd.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Apres la verification du token JWT, la Gateway transmet l'identite aux microservices
 * dans les en-tetes X-User-Id et X-User-Role (utilises par le service bien-etre en Symfony).
 * Les en-tetes envoyes par le navigateur sont ecrases : on ne peut pas se faire passer pour un autre.
 */
@Component
public class UserHeadersFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> ctx.getAuthentication())
                .filter(auth -> auth instanceof JwtAuthenticationToken)
                .cast(JwtAuthenticationToken.class)
                .map(auth -> {
                    String id = auth.getToken().getClaimAsString("preferred_username");
                    if (id == null) {
                        id = auth.getToken().getSubject();
                    }
                    boolean admin = auth.getAuthorities().stream()
                            .anyMatch(a -> "ROLE_admin".equals(a.getAuthority()));
                    String userId = id;
                    return exchange.mutate()
                            .request(r -> r.headers(h -> {
                                h.set("X-User-Id", userId);
                                h.set("X-User-Role", admin ? "ADMIN" : "USER");
                            }))
                            .build();
                })
                .defaultIfEmpty(exchange)
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
