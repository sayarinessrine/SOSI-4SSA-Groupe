package com.mentalhealth.community.service;

import com.mentalhealth.community.dto.SignalementRequest;
import com.mentalhealth.community.dto.SignalementResponse;
import com.mentalhealth.community.exception.ConflitException;
import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.PublicationRepository;
import com.mentalhealth.community.repository.SignalementRepository;
import com.mentalhealth.community.security.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SignalementService {

    private final SignalementRepository signalementRepo;
    private final PublicationRepository publicationRepo;
    private final PublicationService publicationService;
    private final ModerationService moderation;
    private final UtilisateurConnecte utilisateur;

    /** Signaler une publication. Quand le seuil du Config Server est atteint, elle est masquée automatiquement. */
    public SignalementResponse create(SignalementRequest req) {
        Publication p = publicationService.lisible(req.publicationId());
        if (p.getAuteurId().equals(utilisateur.id())) {
            throw new ConflitException("Vous ne pouvez pas signaler votre propre publication");
        }
        if (signalementRepo.existsByPublicationIdAndSignaleurId(p.getId(), utilisateur.id())) {
            throw new ConflitException("Vous avez déjà signalé cette publication");
        }
        Signalement s = signalementRepo.save(Signalement.builder()
                .publicationId(p.getId()).signaleurId(utilisateur.id()).motif(req.motif().trim())
                .statut(StatutSignalement.EN_ATTENTE).dateSignalement(Instant.now())
                .build());

        int enAttente = signalementRepo.findByPublicationIdAndStatut(p.getId(), StatutSignalement.EN_ATTENTE).size();
        if (moderation.seuilAtteint(enAttente)) {
            changerStatut(p, StatutPublication.MASQUEE);
            log.info("Publication {} masquée automatiquement après {} signalements", p.getId(), enAttente);
        }
        return SignalementResponse.de(s, p);
    }

    /** Liste pour l'administrateur, filtrée par statut si besoin. */
    public List<SignalementResponse> list(StatutSignalement statut) {
        List<Signalement> signalements = statut == null
                ? signalementRepo.findAllByOrderByDateSignalementDesc()
                : signalementRepo.findByStatutOrderByDateSignalementDesc(statut);
        return signalements.stream().map(s -> SignalementResponse.de(s, publication(s.getPublicationId()))).toList();
    }

    /** Décision de l'administrateur : elle s'applique à tous les signalements en attente de la même publication. */
    public SignalementResponse decide(String id, boolean accepte) {
        Signalement s = signalementRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Signalement introuvable : " + id));
        if (s.getStatut() != StatutSignalement.EN_ATTENTE) {
            throw new ConflitException("Ce signalement a déjà été traité");
        }
        StatutSignalement decision = accepte ? StatutSignalement.ACCEPTE : StatutSignalement.REJETE;
        List<Signalement> memePublication = signalementRepo.findByPublicationIdAndStatut(s.getPublicationId(), StatutSignalement.EN_ATTENTE);
        memePublication.forEach(x -> x.setStatut(decision));
        signalementRepo.saveAll(memePublication);

        Publication p = publication(s.getPublicationId());
        changerStatut(p, accepte ? StatutPublication.MASQUEE : StatutPublication.VISIBLE);
        s.setStatut(decision);
        return SignalementResponse.de(s, p);
    }

    private void changerStatut(Publication p, StatutPublication statut) {
        p.setStatut(statut);
        publicationRepo.save(p);
    }

    private Publication publication(String id) {
        return publicationRepo.findById(id).orElseThrow(() -> new NotFoundException("Publication introuvable : " + id));
    }
}
