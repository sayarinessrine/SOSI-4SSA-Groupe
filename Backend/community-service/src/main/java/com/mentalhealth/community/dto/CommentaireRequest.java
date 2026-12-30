package com.mentalhealth.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentaireRequest(

        @NotBlank(message = "Le commentaire est vide")
        @Size(max = 1000, message = "Le commentaire est limité à 1000 caractères")
        @Schema(example = "Merci pour le partage, courage à toi !")
        String contenu
) {
}
