package com.mentalhealth.community.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Règles de la communauté, centralisées dans le Config Server (config/community-service.properties).
 * RefreshScope : après POST /actuator/refresh, l'objet est recréé avec les nouvelles valeurs, sans redémarrer.
 * Sans cette annotation, les champs Value garderaient leurs anciennes valeurs.
 */
@Getter
@Component
@RefreshScope
public class ReglesCommunaute {

    @Value("${community.message-bienvenue}")
    private String messageBienvenue;

    /** Nombre de signalements à partir duquel une publication est masquée automatiquement. */
    @Value("${community.moderation.seuil-signalements}")
    private int seuilSignalements;

    @Value("${community.moderation.mots-interdits}")
    private List<String> motsInterdits;
}
