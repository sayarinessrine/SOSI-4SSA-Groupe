package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class GroupeRequest {
    private String nom;
    private String description;
    private String createurId;
}
