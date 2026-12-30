package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.Groupe;
import com.mentalhealth.community.model.RoleMembre;
import com.mentalhealth.community.model.StatutGroupe;
import com.mentalhealth.community.model.Theme;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record GroupeResponse(
        String id,
        String nom,
        String description,
        Theme theme,
        StatutGroupe statut,
        String createurId,
        Instant dateCreation,
        long nombreMembres,
        @Schema(description = "Mon rôle dans ce groupe, null si je n'en suis pas membre")
        RoleMembre monRole
) {
    public static GroupeResponse de(Groupe g, long nombreMembres, RoleMembre monRole) {
        return new GroupeResponse(g.getId(), g.getNom(), g.getDescription(), g.getTheme(), g.getStatut(),
                g.getCreateurId(), g.getDateCreation(), nombreMembres, monRole);
    }
}
