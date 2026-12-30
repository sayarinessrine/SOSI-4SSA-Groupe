package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.TypeReaction;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record ReactionRequest(

        @NotNull(message = "Le type de réaction est obligatoire")
        @Schema(example = "SOUTIEN")
        TypeReaction type
) {
}
