package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.Reaction;
import com.mentalhealth.community.model.TypeReaction;

public record ReactionResponse(String utilisateurId, TypeReaction type) {

    public static ReactionResponse de(Reaction r) {
        return new ReactionResponse(r.getUtilisateurId(), r.getType());
    }
}
