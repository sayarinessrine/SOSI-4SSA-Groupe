package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PublicationRequest(

        @NotBlank(message = "Le groupe est obligatoire")
        @Schema(description = "Identifiant du groupe", example = "677283f1a5c0de0011223344")
        String groupeId,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 120, message = "Le titre est limité à 120 caractères")
        @Schema(example = "Mes astuces avant un examen")
        String titre,

        @NotBlank(message = "Le contenu est obligatoire")
        @Size(max = 2000, message = "Le contenu est limité à 2000 caractères")
        @Schema(example = "Je fais cinq minutes de respiration lente et ça m'aide beaucoup.")
        String contenu
) {
}
