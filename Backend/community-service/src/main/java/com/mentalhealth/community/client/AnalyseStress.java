package com.mentalhealth.community.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Dernière analyse de stress renvoyée par le service Bien-être (on ne lit que le champ utile).
 * predictedStressType : NO_STRESS, EUSTRESS (stress positif), DISTRESS (stress négatif), ou null si aucune analyse.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AnalyseStress(String predictedStressType, boolean serviceIndisponible) {

    public static final AnalyseStress INDISPONIBLE = new AnalyseStress(null, true);
}
