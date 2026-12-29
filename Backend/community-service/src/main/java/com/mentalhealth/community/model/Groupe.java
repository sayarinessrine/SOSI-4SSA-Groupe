package com.mentalhealth.community.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;

/** Entité Groupe — collection MongoDB, ne contient que des identifiants vers les autres services. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "groupes")
public class Groupe {
    @Id
    private String id;
    @NotBlank
    private String nom; // obligatoire
    private String description; // 
    @NotBlank
    private String createurId; // obligatoire, id utilisateur
    private java.time.LocalDateTime dateCreation; // générée
}
