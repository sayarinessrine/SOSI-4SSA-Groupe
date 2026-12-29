package com.sosi.aidedon.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Donne l'identifiant de l'utilisateur connecté (claim "sub" du token Keycloak).
 * En mode sans sécurité (tests locaux), on lit l'en-tête X-User-Id, sinon "utilisateur-test".
 */
@Component
public class CurrentUser {

    public static final String DEV_HEADER = "X-User-Id";

    public String id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject();
        }
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest req = attrs.getRequest();
            String header = req.getHeader(DEV_HEADER);
            if (header != null && !header.isBlank()) {
                return header;
            }
        }
        return "utilisateur-test";
    }

    /** Nom complet lu dans le token (claim "name"), sinon le login, sinon l'identifiant. */
    public String nom() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jwtAuth) {
            String nom = jwtAuth.getToken().getClaimAsString("name");
            if (nom == null || nom.isBlank()) {
                nom = jwtAuth.getToken().getClaimAsString("preferred_username");
            }
            if (nom != null && !nom.isBlank()) {
                return nom;
            }
        }
        return id();
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken)) {
            // mode sans sécurité : on considère l'utilisateur comme admin pour pouvoir tout tester
            return true;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + SecurityConfig.ROLE_ADMIN));
    }

    /** Token brut, pour le propager vers les autres microservices (Feign). */
    public String bearerToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getTokenValue();
        }
        return null;
    }
}
