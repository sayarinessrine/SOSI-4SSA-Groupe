package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class GroupeResponse {
    private String id;
    private String nom;
    private String description;
    private String createurId;
    private java.time.LocalDateTime dateCreation;
}
