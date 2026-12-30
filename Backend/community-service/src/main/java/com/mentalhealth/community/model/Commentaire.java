package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "commentaires")
public class Commentaire {
    @Id
    private String id;
    @Indexed
    private String publicationId;
    private String auteurId;
    private String contenu;
    private Instant dateCommentaire;
}
