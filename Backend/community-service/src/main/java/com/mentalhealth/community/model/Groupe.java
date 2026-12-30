package com.mentalhealth.community.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Groupe de soutien. Les comptes sont dans Keycloak : on garde ici seulement l'identifiant du créateur. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "groupes")
public class Groupe {
    @Id
    private String id;
    @Indexed(unique = true)
    private String nom;
    private String description;
    private Theme theme;
    private StatutGroupe statut;
    private String createurId;
    private Instant dateCreation;
}
