package com.mentalhealth.community.dto;

import com.mentalhealth.community.model.Theme;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Pas de créateur dans la requête : il est lu dans le jeton, donc impossible de se faire passer pour un autre. */
public record GroupeRequest(

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 80, message = "Le nom est limité à 80 caractères")
        @Schema(example = "Gérer le stress des examens")
        String nom,

        @Size(max = 500, message = "La description est limitée à 500 caractères")
        @Schema(example = "Un espace bienveillant pour s'entraider pendant les révisions")
        String description,

        @NotNull(message = "Le thème est obligatoire")
        @Schema(example = "STRESS_ANXIETE")
        Theme theme
) {
}
