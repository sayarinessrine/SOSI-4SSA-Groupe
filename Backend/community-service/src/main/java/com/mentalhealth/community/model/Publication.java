package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "publications")
public class Publication {
    @Id
    private String id;
    @Indexed
    private String groupeId;
    private String auteurId;
    private String titre;
    private String contenu;
    private StatutPublication statut;
    private Instant datePublication;
    private Instant dateModification; // null tant que la publication n'a pas été modifiée
}
