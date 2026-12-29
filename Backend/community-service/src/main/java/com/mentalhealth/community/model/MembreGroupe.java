package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité MembreGroupe — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "membres_groupe")
public class MembreGroupe {
    @Id
    private String id;
    @NotBlank
    private String groupeId; // obligatoire
    @NotBlank
    private String utilisateurId; // obligatoire
    private java.time.LocalDateTime dateAdhesion; // générée
}
