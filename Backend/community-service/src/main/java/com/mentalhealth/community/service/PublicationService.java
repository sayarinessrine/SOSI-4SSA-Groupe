package com.mentalhealth.community.service;
import com.mentalhealth.community.dto.*; import com.mentalhealth.community.exception.NotFoundException;
import com.mentalhealth.community.model.*; import com.mentalhealth.community.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
import java.time.LocalDateTime; import java.util.List;
@Service @RequiredArgsConstructor
public class PublicationService {
    private final PublicationRepository pubRepo; private final GroupeRepository groupeRepo;
    private final CommentaireRepository comRepo; private final ReactionRepository reactRepo;
    public Publication create(PublicationRequest req){
        if(!groupeRepo.existsById(req.getGroupeId())) throw new NotFoundException("Groupe introuvable : " + req.getGroupeId());
        return pubRepo.save(Publication.builder().groupeId(req.getGroupeId()).auteurId(req.getAuteurId()).titre(req.getTitre()).contenu(req.getContenu()).datePublication(LocalDateTime.now()).build());
    }
    public Publication get(String id){ return pubRepo.findById(id).orElseThrow(() -> new NotFoundException("Publication introuvable : " + id)); }
    public List<Publication> byGroupe(String groupeId){ return pubRepo.findByGroupeId(groupeId); }
    public Commentaire addComment(CommentaireRequest req){
        if(!pubRepo.existsById(req.getPublicationId())) throw new NotFoundException("Publication introuvable : " + req.getPublicationId());
        return comRepo.save(Commentaire.builder().publicationId(req.getPublicationId()).auteurId(req.getAuteurId()).contenu(req.getContenu()).dateCommentaire(LocalDateTime.now()).build());
    }
    public List<Commentaire> comments(String pubId){ get(pubId); return comRepo.findByPublicationId(pubId); }
    public Reaction addReaction(ReactionRequest req){
        if(!pubRepo.existsById(req.getPublicationId())) throw new NotFoundException("Publication introuvable");
        if(!List.of("soutien","merci","courage").contains(req.getType())) throw new RuntimeException("Type de réaction invalide : soutien / merci / courage");
        return reactRepo.save(Reaction.builder().publicationId(req.getPublicationId()).utilisateurId(req.getUtilisateurId()).type(req.getType()).build());
    }
    public List<Reaction> reactions(String pubId){ get(pubId); return reactRepo.findByPublicationId(pubId); }
}
