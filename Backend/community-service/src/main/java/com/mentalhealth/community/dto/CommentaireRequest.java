package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CommentaireRequest {
    private String publicationId;
    private String auteurId;
    private String contenu;
}
