package com.mentalhealth.community.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Identité de l'utilisateur, lue dans le jeton JWT déjà vérifié. Jamais dans le corps de la requête. */
@Component
public class UtilisateurConnecte {

    /** Nom d'utilisateur Keycloak (claim preferred_username) : le même que l'en-tête X-User-Id envoyé par la Gateway. */
    public String id() {
        return authentification().getName();
    }

    /** Rôle admin de la plateforme (Keycloak), à ne pas confondre avec l'admin d'un groupe. */
    public boolean estAdmin() {
        return authentification().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_admin"));
    }

    private Authentication authentification() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
