package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité Commentaire — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "commentaires")
public class Commentaire {
    @Id
    private String id;
    @NotBlank
    private String publicationId; // obligatoire
    @NotBlank
    private String auteurId; // obligatoire
    @NotBlank
    private String contenu; // obligatoire
    private java.time.LocalDateTime dateCommentaire; // générée
}
