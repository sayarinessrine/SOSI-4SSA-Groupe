package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.NotificationResponse;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.Notification;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.messaging.DemandeDonEvent;
import com.sosi.aidedon.messaging.UrgenceEvent;
import com.sosi.aidedon.repository.DonneurRepository;
import com.sosi.aidedon.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Notifications des utilisateurs. Elles sont créées à partir des messages RabbitMQ (NotificationListener),
 * puis lues par l'API : chacun ne voit que les siennes.
 */
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository repository;
    private final DonneurRepository donneurRepository;

    public NotificationService(NotificationRepository repository, DonneurRepository donneurRepository) {
        this.repository = repository;
        this.donneurRepository = donneurRepository;
    }

    /** Nouvelle demande de don : une notification pour chaque donneur compatible qui a un compte. */
    public int notifierDonneurs(DemandeDonEvent e) {
        if (!"DEMANDE_CREEE".equals(e.type())) {
            return 0;
        }
        String besoin = "SANG".equals(e.typeDemande())
                ? "du sang pour un receveur " + e.groupeSanguin()
                : "un don d'organe (" + e.typeOrgane() + ")";
        List<Long> ids = e.donneursCibles().stream().map(DemandeDonEvent.DonneurCible::idDonneur).toList();
        List<Notification> notifications = donneurRepository.findAllById(ids).stream()
                .map(Donneur::getUserId)
                .filter(userId -> userId != null) // les donneurs de démonstration n'ont pas de compte
                .map(userId -> new Notification(userId, "Vous pouvez aider : demande de don à " + e.region(),
                        "On recherche " + besoin + " à " + e.region() + " (urgence : " + e.urgence()
                                + "). Demande n°" + e.idDemande() + "."))
                .toList();
        repository.saveAll(notifications);
        return notifications.size();
    }

    /** SOS déclenché ou pris en charge : on informe la personne qui a demandé de l'aide. */
    public void notifierAuteurSos(UrgenceEvent e) {
        String message;
        if ("URGENCE_DECLENCHEE".equals(e.type())) {
            String contacts = e.contacts().stream()
                    .map(c -> c.nom() + " (" + c.telephone() + ")")
                    .collect(Collectors.joining(", "));
            message = "Votre SOS n°" + e.idUrgence() + " est enregistré. "
                    + (contacts.isEmpty() ? "Vous n'avez aucun contact d'urgence : ajoutez-en un." : "Contacts à prévenir : " + contacts + ".");
        } else {
            message = "Votre SOS n°" + e.idUrgence() + " a changé de statut : " + e.statut() + ".";
        }
        repository.save(new Notification(e.userId(), "SOS n°" + e.idUrgence(), message));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mesNotifications(String userId) {
        return repository.findByUserIdOrderByDateCreationDesc(userId).stream().map(NotificationResponse::from).toList();
    }

    public NotificationResponse marquerLue(String userId, Long id) {
        Notification n = trouver(userId, id);
        n.setLue(true);
        return NotificationResponse.from(n);
    }

    public void supprimer(String userId, Long id) {
        repository.delete(trouver(userId, id));
    }

    private Notification trouver(String userId, Long id) {
        return repository.findByIdNotificationAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
    }
}
