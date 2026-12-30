package com.mentalhealth.community.service;

import com.mentalhealth.community.dto.*;
import com.mentalhealth.community.exception.AccesRefuseException;
import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*;
import com.mentalhealth.community.repository.*;
import com.mentalhealth.community.security.UtilisateurConnecte;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublicationService {

    private final PublicationRepository publicationRepo;
    private final CommentaireRepository commentaireRepo;
    private final ReactionRepository reactionRepo;
    private final SignalementRepository signalementRepo;
    private final MembreService membreService;
    private final ModerationService moderation;
    private final UtilisateurConnecte utilisateur;

    // ---- Publications ----

    public List<PublicationResponse> byGroupe(String groupeId) {
        membreService.groupe(groupeId);
        membreService.exigerLecture(groupeId);
        boolean voitMasquees = membreService.peutAdministrer(groupeId);
        return publicationRepo.findByGroupeIdOrderByDatePublicationDesc(groupeId).stream()
                .filter(p -> voitMasquees || p.getStatut() == StatutPublication.VISIBLE)
                .map(this::versReponse)
                .toList();
    }

    public PublicationResponse get(String id) {
        return versReponse(lisible(id));
    }

    public PublicationResponse create(PublicationRequest req) {
        membreService.exigerActif(membreService.groupe(req.groupeId()));
        membreService.exigerMembre(req.groupeId());
        moderation.verifier(req.titre() + " " + req.contenu());
        return versReponse(publicationRepo.save(Publication.builder()
                .groupeId(req.groupeId()).auteurId(utilisateur.id())
                .titre(req.titre().trim()).contenu(req.contenu().trim())
                .statut(StatutPublication.VISIBLE).datePublication(Instant.now())
                .build()));
    }

    public PublicationResponse update(String id, PublicationUpdateRequest req) {
        Publication p = lisible(id);
        if (!p.getAuteurId().equals(utilisateur.id())) {
            throw new AccesRefuseException("Seul l'auteur peut modifier sa publication");
        }
        membreService.exigerActif(membreService.groupe(p.getGroupeId()));
        moderation.verifier(req.titre() + " " + req.contenu());
        p.setTitre(req.titre().trim());
        p.setContenu(req.contenu().trim());
        p.setDateModification(Instant.now());
        return versReponse(publicationRepo.save(p));
    }

    public void delete(String id) {
        Publication p = lisible(id);
        exigerAuteurOuAdmin(p.getAuteurId(), p.getGroupeId());
        supprimerAvecContenu(p.getId());
    }

    /** Appelée quand un groupe est supprimé. */
    void deleteByGroupe(String groupeId) {
        publicationRepo.findByGroupeIdOrderByDatePublicationDesc(groupeId).forEach(p -> supprimerAvecContenu(p.getId()));
    }

    // ---- Commentaires ----

    public List<CommentaireResponse> comments(String publicationId) {
        lisible(publicationId);
        return commentaireRepo.findByPublicationIdOrderByDateCommentaireAsc(publicationId).stream()
                .map(CommentaireResponse::de).toList();
    }

    public CommentaireResponse addComment(String publicationId, CommentaireRequest req) {
        exigerParticipation(lisible(publicationId));
        moderation.verifier(req.contenu());
        return CommentaireResponse.de(commentaireRepo.save(Commentaire.builder()
                .publicationId(publicationId).auteurId(utilisateur.id())
                .contenu(req.contenu().trim()).dateCommentaire(Instant.now())
                .build()));
    }

    public void deleteComment(String publicationId, String commentaireId) {
        Publication p = lisible(publicationId);
        Commentaire c = commentaireRepo.findById(commentaireId)
                .filter(x -> x.getPublicationId().equals(publicationId))
                .orElseThrow(() -> new NotFoundException("Commentaire introuvable : " + commentaireId));
        exigerAuteurOuAdmin(c.getAuteurId(), p.getGroupeId());
        commentaireRepo.delete(c);
    }

    // ---- Réactions ----

    public List<ReactionResponse> reactions(String publicationId) {
        lisible(publicationId);
        return reactionRepo.findByPublicationId(publicationId).stream().map(ReactionResponse::de).toList();
    }

    /** Une seule réaction par personne : réagir une deuxième fois remplace la première. */
    public ReactionResponse react(String publicationId, TypeReaction type) {
        exigerParticipation(lisible(publicationId));
        Reaction r = reactionRepo.findByPublicationIdAndUtilisateurId(publicationId, utilisateur.id())
                .orElseGet(() -> Reaction.builder().publicationId(publicationId).utilisateurId(utilisateur.id()).build());
        r.setType(type);
        return ReactionResponse.de(reactionRepo.save(r));
    }

    public void removeReaction(String publicationId) {
        lisible(publicationId);
        Reaction r = reactionRepo.findByPublicationIdAndUtilisateurId(publicationId, utilisateur.id())
                .orElseThrow(() -> new NotFoundException("Vous n'avez pas réagi à cette publication"));
        reactionRepo.delete(r);
    }

    // ---- Règles d'accès ----

    /** La publication si j'ai le droit de la voir. Masquée, elle n'existe plus (404) pour les simples membres. */
    Publication lisible(String id) {
        Publication p = publicationRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Publication introuvable : " + id));
        membreService.exigerLecture(p.getGroupeId());
        if (p.getStatut() == StatutPublication.MASQUEE && !membreService.peutAdministrer(p.getGroupeId())) {
            throw new NotFoundException("Publication introuvable : " + id);
        }
        return p;
    }

    private void exigerParticipation(Publication p) {
        membreService.exigerMembre(p.getGroupeId());
        membreService.exigerActif(membreService.groupe(p.getGroupeId()));
    }

    private void exigerAuteurOuAdmin(String auteurId, String groupeId) {
        if (!auteurId.equals(utilisateur.id()) && !membreService.peutAdministrer(groupeId)) {
            throw new AccesRefuseException("Seul l'auteur ou un administrateur du groupe peut supprimer ce contenu");
        }
    }

    private void supprimerAvecContenu(String publicationId) {
        commentaireRepo.deleteByPublicationId(publicationId);
        reactionRepo.deleteByPublicationId(publicationId);
        signalementRepo.deleteByPublicationId(publicationId);
        publicationRepo.deleteById(publicationId);
    }

    private PublicationResponse versReponse(Publication p) {
        List<Reaction> reactions = reactionRepo.findByPublicationId(p.getId());
        Map<TypeReaction, Long> parType = reactions.stream()
                .collect(Collectors.groupingBy(Reaction::getType, Collectors.counting()));
        TypeReaction maReaction = reactions.stream()
                .filter(r -> r.getUtilisateurId().equals(utilisateur.id()))
                .map(Reaction::getType).findFirst().orElse(null);
        return new PublicationResponse(p.getId(), p.getGroupeId(), p.getAuteurId(), p.getTitre(), p.getContenu(),
                p.getStatut(), p.getDatePublication(), p.getDateModification(),
                commentaireRepo.countByPublicationId(p.getId()), parType, maReaction);
    }
}
