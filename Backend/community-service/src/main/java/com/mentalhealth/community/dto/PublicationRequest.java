package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PublicationRequest {
    private String groupeId;
    private String auteurId;
    private String titre;
    private String contenu;
}
