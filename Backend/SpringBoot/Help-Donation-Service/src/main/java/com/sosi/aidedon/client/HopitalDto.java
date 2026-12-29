package com.sosi.aidedon.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Hôpital renvoyé par le service Médical (GET /api/hopitaux). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HopitalDto(Long id, String nom, String adresse, String tel, boolean serviceUrgenceDispo) {

    /** Réponse de secours : numéro national d'urgence médicale en Tunisie. */
    public static final HopitalDto SAMU =
            new HopitalDto(null, "SAMU (numéro national d'urgence)", "Toute la Tunisie", "190", true);
}
