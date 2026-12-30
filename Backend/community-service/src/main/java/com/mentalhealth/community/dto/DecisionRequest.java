package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Décision de l'administrateur sur un signalement. */
public record DecisionRequest(

        @NotNull(message = "La décision est obligatoire")
        @Schema(example = "true", description = "true : la publication reste masquée ; false : elle redevient visible")
        Boolean accepte
) {
}
