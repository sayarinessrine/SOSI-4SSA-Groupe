package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.Publication;
import com.mentalhealth.community.model.Signalement;
import com.mentalhealth.community.model.StatutPublication;
import com.mentalhealth.community.model.StatutSignalement;

import java.time.Instant;

/** Contient aussi le texte signalé, pour que l'administrateur puisse décider. */
public record SignalementResponse(
        String id,
        String publicationId,
        String publicationTitre,
        String publicationContenu,
        StatutPublication publicationStatut,
        String signaleurId,
        String motif,
        StatutSignalement statut,
        Instant dateSignalement
) {
    public static SignalementResponse de(Signalement s, Publication p) {
        return new SignalementResponse(s.getId(), p.getId(), p.getTitre(), p.getContenu(), p.getStatut(),
                s.getSignaleurId(), s.getMotif(), s.getStatut(), s.getDateSignalement());
    }
}
