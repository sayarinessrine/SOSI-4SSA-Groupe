package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Adhésion d'un utilisateur à un groupe. L'index unique empêche d'être deux fois membre du même groupe. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "membres_groupe")
@CompoundIndex(name = "membre_unique", def = "{'groupeId': 1, 'utilisateurId': 1}", unique = true)
public class MembreGroupe {
    @Id
    private String id;
    private String groupeId;
    private String utilisateurId;
    private RoleMembre role;
    private Instant dateAdhesion;
}
