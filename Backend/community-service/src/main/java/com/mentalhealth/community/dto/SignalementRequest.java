package com.mentalhealth.community.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SignalementRequest {
    private String publicationId;
    private String signaleurId;
    private String motif;
}
