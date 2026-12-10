package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité Reaction — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "reactions")
public class Reaction {
    @Id
    private String id;
    @NotBlank
    private String publicationId; // obligatoire
    @NotBlank
    private String utilisateurId; // obligatoire
    private String type; // soutien, merci, courage
}
