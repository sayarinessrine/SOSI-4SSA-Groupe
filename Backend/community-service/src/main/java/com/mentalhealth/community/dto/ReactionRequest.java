package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReactionRequest {
    private String publicationId;
    private String utilisateurId;
    private String type;
}
