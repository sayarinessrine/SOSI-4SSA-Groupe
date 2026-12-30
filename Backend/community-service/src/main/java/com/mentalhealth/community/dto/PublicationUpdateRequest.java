package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Modification : pas de groupeId, une publication ne change pas de groupe. */
public record PublicationUpdateRequest(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 120, message = "Le titre est limité à 120 caractères")
        @Schema(example = "Mes astuces avant un examen (mise à jour)")
        String titre,

        @NotBlank(message = "Le contenu est obligatoire")
        @Size(max = 2000, message = "Le contenu est limité à 2000 caractères")
        @Schema(example = "J'ajoute une astuce : préparer son sac la veille.")
        String contenu
) {
}
