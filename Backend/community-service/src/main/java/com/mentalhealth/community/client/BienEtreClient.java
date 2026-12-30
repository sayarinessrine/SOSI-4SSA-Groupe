package com.mentalhealth.community.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Appel synchrone vers le service Bien-être (Symfony).
 * - name : nom du service dans Eureka. Pas d'URL en dur ; s'il y a plusieurs instances, les appels sont répartis.
 * - dismiss404 : le 404 "aucune analyse" est une réponse normale, pas une panne.
 * - fallback : réponse de repli si le service est arrêté ou trop lent.
 */
@FeignClient(name = "${clients.bien-etre.name}", dismiss404 = true, fallback = BienEtreClientFallback.class)
public interface BienEtreClient {

    @GetMapping("/api/bien-etre/predictions/mes/derniere")
    AnalyseStress maDerniereAnalyse();
}
