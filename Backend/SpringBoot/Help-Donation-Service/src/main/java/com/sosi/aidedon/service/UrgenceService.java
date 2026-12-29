package com.sosi.aidedon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sosi.aidedon.client.HopitalClient;
import com.sosi.aidedon.client.HopitalDto;
import com.sosi.aidedon.dto.UrgenceDtos.UrgenceRequest;
import com.sosi.aidedon.dto.UrgenceDtos.UrgenceResponse;
import com.sosi.aidedon.entity.ContactUrgence;
import com.sosi.aidedon.entity.Urgence;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.messaging.AideDonEventPublisher;
import com.sosi.aidedon.messaging.UrgenceEvent;
import com.sosi.aidedon.repository.ContactUrgenceRepository;
import com.sosi.aidedon.repository.UrgenceRepository;
import com.sosi.aidedon.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

/**
 * Alertes d'urgence (bouton SOS).
 * Scénario : l'utilisateur déclenche un SOS -> enregistrement en base
 * -> appel Feign au service Médical pour proposer les hôpitaux avec un service d'urgence
 * -> publication d'un événement RabbitMQ (contacts + position), lu par NotificationListener.
 */
@Service
@Transactional
public class UrgenceService {

    private static final Logger log = LoggerFactory.getLogger(UrgenceService.class);

    /** On ne propose que quelques hôpitaux : en urgence, il faut choisir vite. */
    static final int MAX_HOPITAUX = 3;

    private final UrgenceRepository urgenceRepository;
    private final ContactUrgenceRepository contactRepository;
    private final HopitalClient hopitalClient;
    private final AideDonEventPublisher publisher;

    public UrgenceService(UrgenceRepository urgenceRepository, ContactUrgenceRepository contactRepository, HopitalClient hopitalClient, AideDonEventPublisher publisher) {
        this.urgenceRepository = urgenceRepository;
        this.contactRepository = contactRepository;
        this.hopitalClient = hopitalClient;
        this.publisher = publisher;
    }

    public UrgenceResponse declencher(String userId, String nomUtilisateur, UrgenceRequest req) {
        Urgence urgence = Urgence.builder()
                .userId(userId)
                .nomUtilisateur(nomUtilisateur)
                .dateUrgence(LocalDate.now())
                .heureUrgence(LocalTime.now().withNano(0))
                .message(req.message() == null || req.message().isBlank()
                        ? "Alerte SOS déclenchée depuis l'application SOSI"
                        : req.message().trim())
                .latitude(req.latitude())
                .longitude(req.longitude())
                .statut(StatutUrgence.EN_ATTENTE)
                .build();
        urgence = urgenceRepository.save(urgence);

        List<ContactUrgence> contacts = contactRepository.findByUserId(userId);
        publisher.publierUrgence(construireEvent("URGENCE_DECLENCHEE", urgence, contacts));

        log.info("SOS {} déclenché par {} ({} contacts à prévenir)", urgence.getIdUrgence(), userId, contacts.size());
        return UrgenceResponse.from(urgence, contacts.size(), hopitauxUrgence());
    }

    /**
     * Hôpitaux qui ont un service d'urgence disponible (appel synchrone au service Médical).
     * Si le service Médical est arrêté, le repli renvoie le SAMU (190) : le SOS n'est jamais bloqué.
     */
    @Transactional(readOnly = true)
    public List<HopitalDto> hopitauxUrgence() {
        List<HopitalDto> hopitaux = hopitalClient.hopitaux(true);
        return hopitaux.isEmpty()
                ? List.of(HopitalDto.SAMU)
                : hopitaux.stream().limit(MAX_HOPITAUX).toList();
    }

    @Transactional(readOnly = true)
    public List<UrgenceResponse> mesUrgences(String userId) {
        return urgenceRepository.findByUserIdOrderByDateUrgenceDescHeureUrgenceDesc(userId)
                .stream().map(UrgenceResponse::from).toList();
    }

    /** Urgences à traiter (vue aidant / admin). */
    @Transactional(readOnly = true)
    public List<UrgenceResponse> urgencesActives() {
        return urgenceRepository.findByStatutInOrderByDateUrgenceDescHeureUrgenceDesc(
                        EnumSet.of(StatutUrgence.EN_ATTENTE, StatutUrgence.EN_COURS))
                .stream().map(UrgenceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UrgenceResponse detail(Long id, String userId, boolean admin) {
        return UrgenceResponse.from(trouverAutorisee(id, userId, admin));
    }

    public UrgenceResponse changerStatut(Long id, StatutUrgence nouveau, String userId, boolean admin) {
        Urgence urgence = trouverAutorisee(id, userId, admin);
        // L'utilisateur lui-même peut seulement annuler une fausse alerte.
        if (!admin && nouveau != StatutUrgence.ANNULEE) {
            throw new BusinessException("Vous pouvez seulement annuler votre propre alerte");
        }
        if (!urgence.getStatut().peutPasserA(nouveau)) {
            throw new BusinessException("Transition impossible : " + urgence.getStatut() + " -> " + nouveau, true);
        }
        urgence.setStatut(nouveau);
        publisher.publierUrgence(construireEvent("URGENCE_STATUT_CHANGE", urgence,
                contactRepository.findByUserId(urgence.getUserId())));
        return UrgenceResponse.from(urgence);
    }

    private Urgence trouverAutorisee(Long id, String userId, boolean admin) {
        Urgence u = urgenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Urgence", id));
        if (!admin && !u.getUserId().equals(userId)) {
            // On ne révèle pas l'existence d'une urgence d'un autre utilisateur.
            throw new ResourceNotFoundException("Urgence", id);
        }
        return u;
    }

    private UrgenceEvent construireEvent(String type, Urgence u, List<ContactUrgence> contacts) {
        List<UrgenceEvent.Contact> cibles = contacts.stream()
                .map(c -> new UrgenceEvent.Contact(c.getNom(), c.getLien(), c.getTelephone(), c.getEmail()))
                .toList();
        return new UrgenceEvent(type, u.getIdUrgence(), u.getUserId(), u.getNomUtilisateur(), u.getMessage(),
                u.getLatitude(), u.getLongitude(), GeoUtils.lienCarte(u.getLatitude(), u.getLongitude()),
                u.getStatut().name(), cibles, LocalDateTime.now());
    }
}
