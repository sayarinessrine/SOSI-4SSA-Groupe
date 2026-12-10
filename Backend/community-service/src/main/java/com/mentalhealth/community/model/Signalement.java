package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité Signalement — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "signalements")
public class Signalement {
    @Id
    private String id;
    @NotBlank
    private String publicationId; // obligatoire
    @NotBlank
    private String signaleurId; // obligatoire
    @NotBlank
    private String motif; // obligatoire
    private java.time.LocalDateTime dateSignalement; // générée
}
