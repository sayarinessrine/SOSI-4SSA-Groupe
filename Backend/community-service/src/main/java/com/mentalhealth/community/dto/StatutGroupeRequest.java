package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.StatutGroupe;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatutGroupeRequest(

        @NotNull(message = "Le statut est obligatoire")
        @Schema(example = "ARCHIVE")
        StatutGroupe statut
) {
}
