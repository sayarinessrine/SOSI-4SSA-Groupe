package com.sosi.aidedon.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Communication synchrone (REST) avec le service Médical.
 * - name : nom du service dans Eureka. Pas d'URL en dur : Eureka donne l'adresse et,
 *   s'il y a plusieurs instances, Spring Cloud LoadBalancer répartit les appels.
 * - fallback : réponse de repli si le service Médical est arrêté ou trop lent (Circuit Breaker Resilience4j).
 */
@FeignClient(
        name = "${sosi.clients.medical-service.name:medical-services-service}",
        fallback = HopitalClientFallback.class
)
public interface HopitalClient {

    @GetMapping("/api/hopitaux")
    List<HopitalDto> hopitaux(@RequestParam("serviceUrgenceDispo") boolean serviceUrgenceDispo);
}
