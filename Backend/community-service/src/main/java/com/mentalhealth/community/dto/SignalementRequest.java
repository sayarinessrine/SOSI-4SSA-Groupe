package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignalementRequest(

        @NotBlank(message = "La publication est obligatoire")
        @Schema(description = "Identifiant de la publication", example = "677283f1a5c0de0011223355")
        String publicationId,

        @NotBlank(message = "Le motif est obligatoire")
        @Size(max = 300, message = "Le motif est limité à 300 caractères")
        @Schema(example = "Propos blessants")
        String motif
) {
}
