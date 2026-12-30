package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.MembreGroupe;
import com.mentalhealth.community.model.RoleMembre;

import java.time.Instant;

public record MembreResponse(String utilisateurId, RoleMembre role, Instant dateAdhesion) {

    public static MembreResponse de(MembreGroupe m) {
        return new MembreResponse(m.getUtilisateurId(), m.getRole(), m.getDateAdhesion());
    }
}
