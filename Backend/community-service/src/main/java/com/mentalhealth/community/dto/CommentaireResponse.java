package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.Commentaire;

import java.time.Instant;

public record CommentaireResponse(String id, String publicationId, String auteurId, String contenu, Instant dateCommentaire) {

    public static CommentaireResponse de(Commentaire c) {
        return new CommentaireResponse(c.getId(), c.getPublicationId(), c.getAuteurId(), c.getContenu(), c.getDateCommentaire());
    }
}
