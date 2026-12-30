package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Un utilisateur ne peut signaler une publication qu'une seule fois (index unique). */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "signalements")
@CompoundIndex(name = "signalement_unique", def = "{'publicationId': 1, 'signaleurId': 1}", unique = true)
public class Signalement {
    @Id
    private String id;
    private String publicationId;
    private String signaleurId;
    private String motif;
    private StatutSignalement statut;
    private Instant dateSignalement;
}
