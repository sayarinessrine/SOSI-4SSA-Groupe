package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record RecommandationResponse(
        @Schema(description = "true si le conseil vient de l'analyse du service Bien-être, false si c'est le repli (groupes populaires)")
        boolean personnalise,
        @Schema(example = "Votre dernière analyse indique un stress négatif : ces groupes peuvent vous aider.")
        String motif,
        List<GroupeResponse> groupes
) {
}
