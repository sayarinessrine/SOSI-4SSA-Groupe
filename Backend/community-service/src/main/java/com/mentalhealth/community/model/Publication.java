package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité Publication — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "publications")
public class Publication {
    @Id
    private String id;
    @NotBlank
    private String groupeId; // obligatoire
    @NotBlank
    private String auteurId; // obligatoire
    @NotBlank
    private String titre; // obligatoire
    @NotBlank
    private String contenu; // obligatoire
    private java.time.LocalDateTime datePublication; // générée
}
