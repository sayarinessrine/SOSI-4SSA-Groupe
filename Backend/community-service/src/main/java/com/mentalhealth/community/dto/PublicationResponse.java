package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.StatutPublication;
import com.mentalhealth.community.model.TypeReaction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

public record PublicationResponse(
        String id,
        String groupeId,
        String auteurId,
        String titre,
        String contenu,
        StatutPublication statut,
        Instant datePublication,
        Instant dateModification,
        long nombreCommentaires,
        @Schema(description = "Nombre de réactions par type", example = "{\"SOUTIEN\": 2, \"MERCI\": 1}")
        Map<TypeReaction, Long> reactions,
        @Schema(description = "Ma réaction, null si je n'ai pas réagi")
        TypeReaction maReaction
) {
}
