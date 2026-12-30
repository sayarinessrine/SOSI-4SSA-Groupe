package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** Une seule réaction par utilisateur et par publication (index unique). */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "reactions")
@CompoundIndex(name = "reaction_unique", def = "{'publicationId': 1, 'utilisateurId': 1}", unique = true)
public class Reaction {
    @Id
    private String id;
    private String publicationId;
    private String utilisateurId;
    private TypeReaction type;
}
