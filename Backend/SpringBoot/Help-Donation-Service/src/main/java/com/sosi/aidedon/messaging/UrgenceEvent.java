package com.sosi.aidedon.messaging;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Événement publié dans RabbitMQ (file urgenceQueue) quand un utilisateur déclenche un SOS
 * ou quand le statut d'une urgence change.
 * Lu par NotificationListener, qui crée une notification pour l'auteur du SOS.
 */
public record UrgenceEvent(
        String type,              // URGENCE_DECLENCHEE | URGENCE_STATUT_CHANGE
        Long idUrgence,
        String userId,
        String nomUtilisateur,
        String message,
        Double latitude,
        Double longitude,
        String lienCarte,
        String statut,
        List<Contact> contacts,
        LocalDateTime dateEvenement
) {
    public record Contact(String nom, String lien, String telephone, String email) {
    }
}
